# playback_manager.py
import os
import subprocess
import threading
from flask import Flask, jsonify, request

# Constants
PLAYLIST_DIR = "/app/music"
SUPPORTED_FORMATS = (".mp3", ".wav")
LOOP_PLAYLIST = True  # Set to False if you don't want looping

# Initialize Flask app
app = Flask(__name__)

def run_command(command):
    """Run a shell command."""
    try:
        subprocess.run(command, shell=True, check=True)
    except subprocess.CalledProcessError as e:
        print(f"[!] Error occurred while running command: {e}")


class PlaylistManager:
    def __init__(self, playlist_dir):
        self.playlist_dir = playlist_dir
        self.playlist = self.load_playlist()
        self.current_index = 0
        self.is_playing = False
        self.playback_thread = None

    def load_playlist(self):
        """Scan the directory and load supported audio files."""
        files = [
            os.path.join(self.playlist_dir, f)
            for f in sorted(os.listdir(self.playlist_dir))
            if f.endswith(SUPPORTED_FORMATS)
        ]
        print(f"[+] Playlist loaded with {len(files)} tracks.")
        return files

    def play_track(self, index):  # <<< FIXED INDENTATION
        """Play a specific track by index."""
        if 0 <= index < len(self.playlist):
            mp3_file = self.playlist[index]
            print(f"[+] Now playing ({index + 1}/{len(self.playlist)}): {mp3_file}")
            run_command(f'mpg123 "{mp3_file}"')
        else:
            print("[!] Invalid track index.")

    def start_playback(self):
        """Start playback loop in a separate thread."""
        if self.is_playing:
            print("[!] Playback already running.")
            return

        self.is_playing = True
        self.playback_thread = threading.Thread(target=self.playback_loop)
        self.playback_thread.start()

    def playback_loop(self):
        """Playback loop handling the playlist."""
        while self.is_playing:
            self.play_track(self.current_index)

            # Move to next track or loop back
            self.current_index += 1
            if self.current_index >= len(self.playlist):
                if LOOP_PLAYLIST:
                    self.current_index = 0
                else:
                    print("[+] End of playlist.")
                    self.is_playing = False

    def stop_playback(self):
        """Stop the playback loop."""
        self.is_playing = False
        if self.playback_thread:
            self.playback_thread.join()

    def next_track(self):
        """Skip to next track."""
        print("[+] Skipping to next track.")
        self.stop_playback()
        self.current_index += 1
        if self.current_index >= len(self.playlist):
            self.current_index = 0
        self.start_playback()

    def previous_track(self):
        """Go to previous track."""
        print("[+] Going back to previous track.")
        self.stop_playback()
        self.current_index -= 1
        if self.current_index < 0:
            self.current_index = len(self.playlist) - 1
        self.start_playback()


# Instantiate PlaylistManager
playlist_manager = PlaylistManager(PLAYLIST_DIR)

# Flask routes to control playback
@app.route("/play", methods=["GET"])
def play():
    if not playlist_manager.is_playing:
        playlist_manager.start_playback()
        return jsonify({"status": "playing"}), 200
    return jsonify({"status": "already playing"}), 400

@app.route("/stop", methods=["GET"])
def stop():
    playlist_manager.stop_playback()
    return jsonify({"status": "stopped"}), 200

@app.route("/next", methods=["GET"])
def next_track():
    playlist_manager.next_track()
    return jsonify({"status": "next track"}), 200

@app.route("/previous", methods=["GET"])
def previous_track():
    playlist_manager.previous_track()
    return jsonify({"status": "previous track"}), 200

if __name__ == "__main__":
    print("Playback service running...")
    app.run(host="0.0.0.0", port=5000) 