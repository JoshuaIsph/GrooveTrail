import os
import subprocess
import threading
import time
import requests
from flask import Flask, jsonify, request
import psycopg2
from mutagen.mp3 import MP3
from mutagen.id3 import ID3, TIT2
import logging
import sys

# Constants
SUPPORTED_FORMATS = (".mp3", ".wav")  # Supported audio file formats
LOOP_PLAYLIST = True  # Whether to loop the playlist after it ends
BLE_MANAGER_URL = "http://groovetrail-ble:8000/send_song_title"  # URL for sending song titles via BLE
DATABASE_URL = os.getenv("DATABASE_URL")  # Database connection URL from environment variables

# Configure logging
LOG_TO_FILE = os.getenv("LOG_TO_FILE", "1") == "1"  # Enable logging to file by default
if LOG_TO_FILE:
    logging.basicConfig(
        filename="/var/log/groovetrail/groovetrail.log",
        level=logging.INFO,
        format='[playback] %(asctime)s - %(levelname)s - %(message)s',
    )

    # Redirect stdout and stderr to the logger
    class PrintLogger:
        def __init__(self, logger):
            self.logger = logger

        def write(self, message):
            if message.strip():
                self.logger.info(message.strip())

        def flush(self):
            pass

    sys.stdout = PrintLogger(logging.getLogger())
    sys.stderr = PrintLogger(logging.getLogger())

# Initialize Flask app
app = Flask(__name__)

def get_db_connection():
    """
    Establish and return a new PostgreSQL database connection using the DATABASE_URL.
    This function is reused for all DB-related operations to ensure fresh connections.
    """
    conn = psycopg2.connect(DATABASE_URL)
    return conn

class PlaylistManager:
    """
    Manages playlist operations such as loading, playing, stopping, and skipping tracks.
    """

    def __init__(self):
        """
        Initialize the PlaylistManager with default values and threading mechanisms.
        """
        self.playlist = []  # List of tracks in the playlist
        self.current_index = 0  # Index of the currently playing track
        self.current_playlist_id = None  # ID of the currently playing playlist
        self.current_song_name = None  # Name of the currently playing song
        self.current_song_id = None  # ID of the currently playing song
        self.playback_thread = None  # Thread for managing playback
        self.current_process = None  # Subprocess for playing audio
        self.stop_event = threading.Event()  # Event to signal stopping playback
        self.skip_event = threading.Event()  # Event to signal skipping tracks
        self.playback_lock = threading.Lock()  # Lock to synchronize playback operations

    def load_playlist(self, playlist_id, full_reload=False):
        """
        Load songs for the given playlist_id from the database.

        Args:
            playlist_id (int): ID of the playlist to load.
            full_reload (bool): If True, replace the entire playlist with DB contents.
                                If False, append new tracks only.

        Returns:
            list: List of file paths for the loaded playlist.
        """
        try:
            conn = get_db_connection()
            cur = conn.cursor()

            # Check if the playlist exists
            if playlist_id != 0:
                cur.execute("SELECT COUNT(*) FROM playlists WHERE id = %s;", (playlist_id,))
                playlist_exists = cur.fetchone()[0]
            else:
                playlist_exists = False

            # Load default playlist if the given playlist is invalid
            if not playlist_exists:
                print("[!] Playlist not found or ID is 0. Loading default playlist.")
                cur.execute('SELECT id FROM playlists WHERE "default" = TRUE LIMIT 1;')
                default_playlist = cur.fetchone()
                if not default_playlist:
                    print("[!] No default playlist found in the database.")
                    cur.close()
                    conn.close()
                    return []
                playlist_id = default_playlist[0]

            # Fetch songs from the database
            cur.execute("""
                SELECT s.file_path
                FROM songs s
                JOIN playlist_song_association psa ON s.id = psa.song_id
                WHERE psa.playlist_id = %s;
            """, (playlist_id,))
            db_files = [row[0] for row in cur.fetchall()]

            cur.close()
            conn.close()

            # Handle full reload or incremental updates
            if full_reload:
                print("[=] Performing full reload of playlist.")
                self.playlist = db_files
                self.current_index = 0
            else:
                new_files = [f for f in db_files if f not in self.playlist]
                removed_files = [f for f in self.playlist if f not in db_files]

                if new_files:
                    self.playlist.extend(new_files)
                    print(f"[+] Added {len(new_files)} new track(s) to the playlist.")

                if removed_files:
                    print(f"[-] Removing {len(removed_files)} track(s) no longer in the DB.")
                    self.playlist = [f for f in self.playlist if f in db_files]

            print(f"[+] Loaded playlist {playlist_id} with {len(self.playlist)} track(s).")
            for track in self.playlist:
                print(f"  - {track}")
            return self.playlist

        except Exception as e:
            print(f"[!] Error loading playlist {playlist_id} from database: {e}")
            return []

    def play_track(self, index):
        """
        Play a specific track from the playlist.

        Args:
            index (int): Index of the track to play.

        Returns:
            bool: True if the track finished playing, False otherwise.
        """
        if not 0 <= index < len(self.playlist):
            print("[!] Invalid track index.")
            return False

        mp3_file = self.playlist[index]

        # Extract metadata from the audio file
        try:
            audio = MP3(mp3_file, ID3=ID3)
            song_title = audio.get("TIT2", os.path.splitext(os.path.basename(mp3_file))[0]).text[0]
        except Exception as e:
            print(f"[!] Failed to read metadata: {e}")
            song_title = os.path.splitext(os.path.basename(mp3_file))[0]

        # Fetch song ID from the database
        try:
            conn = get_db_connection()
            cur = conn.cursor()

            cur.execute("SELECT id, artist FROM songs WHERE file_path = %s;", (mp3_file,))
            result = cur.fetchone()

            if result:
                song_id, song_title = result
            else:
                print(f"[!] Song not found in database for path: {mp3_file}")
                song_id = None
                song_title = os.path.splitext(os.path.basename(mp3_file))[0]

            cur.close()
            conn.close()
        except Exception as e:
            print(f"[!] Database error: {e}")
            song_id = None

        self.current_song_name = song_title
        self.current_song_id = song_id

        print(f"[+] Now playing ({index + 1}/{len(self.playlist)}): {song_title}")

        # Send song title via BLE
        try:
            response = requests.post(BLE_MANAGER_URL, json={"song_title": song_title})
            if response.status_code == 200:
                print(f"[+] Song title '{song_title}' sent successfully via BLE.")
            else:
                print(f"[!] Failed to send song title: {response.text}")
        except requests.exceptions.RequestException as e:
            print(f"[!] Error sending song title: {e}")

        # Start playback process
        with self.playback_lock:
            if self.current_process and self.current_process.poll() is None:
                self.current_process.terminate()
                self.current_process.wait(timeout=1.0)

            self.current_process = subprocess.Popen(["mpg123", mp3_file])

        try:
            while self.current_process.poll() is None:
                if self.stop_event.is_set() or self.skip_event.is_set():
                    self.current_process.terminate()
                    self.current_process.wait(timeout=1.0)
                    return False
                time.sleep(0.1)
            return True
        except Exception as e:
            print(f"[!] Error while playing track: {e}")
            return False

    def playback_loop(self):
        """
        Continuously play tracks in the playlist until stopped or skipped.
        """
        while not self.stop_event.is_set():
            track_finished = self.play_track(self.current_index)

            if self.stop_event.is_set():
                break

            if self.skip_event.is_set():
                self.skip_event.clear()
                continue

            if track_finished:
                with self.playback_lock:
                    self.current_index += 1
                    if self.current_index >= len(self.playlist):
                        if LOOP_PLAYLIST:
                            self.current_index = 0
                        else:
                            break

    def start_playback(self, playlist_id):
        """
        Start playback for the given playlist ID.

        Args:
            playlist_id (int): ID of the playlist to play.

        Returns:
            bool: True if playback started successfully, False otherwise.
        """
        if self.playback_thread and self.playback_thread.is_alive():
            print("[!] Playback already running.")
            return False

        loaded_playlist = self.load_playlist(playlist_id)
        if not loaded_playlist:
            print(f"[!] No tracks available in playlist {playlist_id}.")
            return False

        self.playlist = loaded_playlist
        self.current_index = 0
        self.current_playlist_id = playlist_id

        print(f"[+] Starting playback loop for playlist {playlist_id}.")
        self.stop_event.clear()
        self.skip_event.clear()
        self.playback_thread = threading.Thread(target=self.playback_loop)
        self.playback_thread.start()
        return True

    def stop_playback(self):
        """
        Stop the current playback and reset the playlist state.
        """
        print("[+] Stopping playback.")
        self.current_playlist_id = None
        self.stop_event.set()

        with self.playback_lock:
            if self.current_process and self.current_process.poll() is None:
                self.current_process.terminate()
                try:
                    self.current_process.wait(timeout=1.0)
                except subprocess.TimeoutExpired:
                    self.current_process.kill()

        if self.playback_thread and self.playback_thread.is_alive():
            self.playback_thread.join(timeout=2.0)
            if self.playback_thread.is_alive():
                print("[!] Playback thread did not terminate cleanly.")

    def next_track(self):
        """
        Skip to the next track in the playlist.
        """
        print("[+] Skipping to next track.")
        self.skip_event.set()
        self.current_index += 1
        if self.current_index >= len(self.playlist):
            self.current_index = 0

    def previous_track(self):
        """
        Go back to the previous track in the playlist.
        """
        print("[+] Going back to previous track.")
        self.skip_event.set()
        self.current_index -= 1
        if self.current_index < 0:
            self.current_index = len(self.playlist) - 1

# Instantiate PlaylistManager
playlist_manager = PlaylistManager()

# Flask routes
@app.route("/play/<int:playlist_id>", methods=["POST", "GET"])
def play(playlist_id):
    """
    Start playback for the specified playlist ID.

    Args:
        playlist_id (int): ID of the playlist to play.

    Returns:
        Response: JSON response with the status of the playback request.
    """
    print(f"[+] Request to play playlist {playlist_id}.")
    try:
        if playlist_manager.start_playback(playlist_id):
            return jsonify({"status": "playing", "playlist_id": playlist_id}), 200
        return jsonify({"status": "failed to start playback", "playlist_id": playlist_id}), 400
    except Exception as e:
        print(f"[!] Error in /play endpoint: {e}")
        return jsonify({"status": "error", "message": str(e)}), 500

@app.route("/stop", methods=["GET"])
def stop():
    """
    Stop the current playback.

    Returns:
        Response: JSON response indicating the playback has stopped.
    """
    playlist_manager.stop_playback()
    return jsonify({"status": "stopped"}), 200

@app.route("/next", methods=["GET"])
def next_track():
    """
    Skip to the next track in the playlist.

    Returns:
        Response: JSON response indicating the next track action.
    """
    playlist_manager.next_track()
    return jsonify({"status": "next track"}), 200

@app.route("/previous", methods=["GET"])
def previous_track():
    """
    Go back to the previous track in the playlist.

    Returns:
        Response: JSON response indicating the previous track action.
    """
    playlist_manager.previous_track()
    return jsonify({"status": "previous track"}), 200

@app.route("/reload/<int:playlist_id>", methods=["POST"])
def reload_playlist(playlist_id):
    """
    Reload the specified playlist, syncing it with the database.

    Args:
        playlist_id (int): ID of the playlist to reload.

    Returns:
        Response: JSON response with the status of the reload request.
    """
    print(f"[+] Request to reload playlist {playlist_id}.")
    try:
        if playlist_id == playlist_manager.current_playlist_id:
            print("[=] Reloading same playlist. Syncing with DB (adds/removes).")
            playlist_manager.load_playlist(playlist_id, full_reload=True)
            return jsonify({"status": "reloaded", "playlist_id": playlist_id, "action": "synced"}), 200
        elif playlist_manager.current_playlist_id is not None:
            print("[=] Reloading new playlist. Clearing current playlist and restarting playback.")
            playlist_manager.stop_playback()
            playlist_manager.current_playlist_id = None
            if playlist_manager.start_playback(playlist_id):
                return jsonify({"status": "reloaded", "playlist_id": playlist_id, "action": "replaced"}), 200
            return jsonify({"status": "failed to reload", "playlist_id": playlist_id}), 400
        else:
            return jsonify({"status":"nothing to reaload"}), 200
    except Exception as e:
        print(f"[!] Error in /reload endpoint: {e}")
        return jsonify({"status": "error", "message": str(e)}), 500

@app.route("/current-playlist-id", methods=["GET"])
def current_playlist_id():
    """
    Get the ID of the currently playing playlist.

    Returns:
        Response: JSON response with the current playlist ID.
    """
    return jsonify({"current_playlist_id": playlist_manager.current_playlist_id}), 200

@app.route("/current-song", methods=["GET"])
def current_song_name():
    """
    Get the name of the currently playing song.

    Returns:
        Response: JSON response with the current song name.
    """
    return jsonify({"current_song_name": playlist_manager.current_song_name}), 200

@app.route("/current-song-id", methods=["GET"])
def current_song_id():
    """
    Get the ID of the currently playing song.

    Returns:
        Response: JSON response with the current song ID.
    """
    return jsonify({"current_song_id": playlist_manager.current_song_id}), 200

if __name__ == "__main__":
    """
    Entry point for the playback service. Starts the Flask app.
    """
    print("Playback service running...")
    app.run(host="0.0.0.0", port=5000)