import os
import subprocess
import threading
import requests
from flask import Flask, jsonify, request


# Constants
PLAYLIST_DIR = "/app/music"
SUPPORTED_FORMATS = (".mp3", ".wav")
LOOP_PLAYLIST = True  # Set to False if you don't want looping

BLE_MANAGER_URL = "http://groovetrail-ble:8000/send_song_title"

# Initialize Flask app
app = Flask(__name__)


def run_command_non_blocking(command):
    """
    Run a shell command as a subprocess (non-blocking).
    Directly executes the command without an intermediate shell.
    """
    try:
        process = subprocess.Popen(command)
        return process
    except Exception as e:
        print(f"[!] Error occurred while running command: {e}")
        return None


class PlaylistManager:
    def __init__(self, playlist_dir):
        self.playlist_dir = playlist_dir
        self.playlist = self.load_playlist()
        self.current_index = 0
        self.is_playing = False
        self.playback_thread = None
        self.current_process = None

    def load_playlist(self):
        """
        Scan the directory and load supported audio files.
        """
        files = [
            os.path.join(self.playlist_dir, f)
            for f in sorted(os.listdir(self.playlist_dir))
            if f.lower().endswith(SUPPORTED_FORMATS)
        ]
        print(f"[+] Playlist loaded with {len(files)} tracks.")
        return files

    def play_track(self, index):
        """
        Play a specific track by index.
        """
        if 0 <= index < len(self.playlist):
            mp3_file = self.playlist[index]
            # Extrahiere nur den Dateinamen ohne Pfad und ohne Endung
            song_title = os.path.splitext(os.path.basename(mp3_file))[0]
            print(f"[+] Now playing ({index + 1}/{len(self.playlist)}): {song_title}")

            # API-Call Songtitel an den BLE-Manager senden
            try:
                response = requests.post(BLE_MANAGER_URL, json={"song_title": song_title})
                if response.status_code == 200:
                    print(f"[+] Song title '{song_title}' sent successfully via BLE.")
                else:
                    print(f"[!] Failed to send song title: {response.text}")
            except requests.exceptions.RequestException as e:
                print(f"[!] Error sending song title: {e}")

            # Start playback process
            self.current_process = run_command_non_blocking(["mpg123", mp3_file])

            try:
                # Monitor the process
                while self.current_process.poll() is None:
                    if not self.is_playing:
                        print("[+] Stopping current track.")
                        self.current_process.terminate()
                        self.current_process.wait()
                        break
            except Exception as e:
                print(f"[!] Error while playing track: {e}")
            finally:
                self.current_process = None
        else:
            print("[!] Invalid track index.")

    def start_playback(self):
        """
        Start playback loop in a separate thread.
        """
        if self.is_playing:
            print("[!] Playback already running.")
            return

        print("[+] Starting playback loop.")
        self.is_playing = True
        self.playback_thread = threading.Thread(target=self.playback_loop)
        self.playback_thread.start()

    def playback_loop(self):
        """
        Playback loop handling the playlist.
        """
        while self.is_playing:
            self.play_track(self.current_index)

            if not self.is_playing:
                break  # Playback stopped during the track

            # Move to next track or loop back
            self.current_index += 1
            if self.current_index >= len(self.playlist):
                if LOOP_PLAYLIST:
                    self.current_index = 0
                else:
                    print("[+] End of playlist.")
                    self.is_playing = False

    def stop_playback(self):
        """
        Stop playback and terminate any running track process.
        """
        print("[+] stop_playback() called.")
        self.is_playing = False

        if self.current_process:
            print(f"[+] Current process: {self.current_process.pid}")
            if self.current_process.poll() is None:
                print("[+] Terminating current track process.")
                self.current_process.terminate()
                try:
                    self.current_process.wait(timeout=5)
                    print("[+] Current track process terminated.")
                except subprocess.TimeoutExpired:
                    print("[!] Process did not terminate in time. Killing it.")
                    self.current_process.kill()
                    self.current_process.wait()
                    print("[+] Process killed.")
            else:
                print("[!] Process already finished.")
            self.current_process = None
        else:
            print("[!] No active process to terminate.")

        if self.playback_thread:
            print("[+] Waiting for playback thread to finish.")
            self.playback_thread.join()
            print("[+] Playback thread stopped.")
            self.playback_thread = None
        else:
            print("[!] No active thread to join.")

    def next_track(self):
        """
        Skip to the next track.
        """
        print("[+] Skipping to next track.")
        self.stop_playback()
        self.current_index += 1
        if self.current_index >= len(self.playlist):
            self.current_index = 0
        self.start_playback()

    def previous_track(self):
        """
        Go to the previous track.
        """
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
