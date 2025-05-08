import os
import subprocess
import threading
import time
import requests
from flask import Flask, jsonify, request

# Constants
PLAYLIST_DIR = "/app/music"
SUPPORTED_FORMATS = (".mp3", ".wav")
LOOP_PLAYLIST = True
BLE_MANAGER_URL = "http://groovetrail-ble:8000/send_song_title"

import logging
import sys

LOG_TO_FILE = os.getenv("LOG_TO_FILE", "1") == "1"  # Standardmäßig aktiv

if LOG_TO_FILE:
    logging.basicConfig(
        filename="/var/log/groovetrail/groovetrail.log",
        level=logging.INFO,
        format='[playback] %(asctime)s - %(levelname)s - %(message)s',
    )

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

app = Flask(__name__)

class PlaylistManager:
    def __init__(self, playlist_dir):
        self.playlist_dir = playlist_dir
        self.playlist = self.load_playlist()
        self.current_index = 0
        self.playback_thread = None
        self.current_process = None
        self.stop_event = threading.Event()
        self.skip_event = threading.Event()
        self.playback_lock = threading.Lock()

    def load_playlist(self):
        files = [
            os.path.join(self.playlist_dir, f)
            for f in sorted(os.listdir(self.playlist_dir))
            if f.lower().endswith(SUPPORTED_FORMATS)
        ]
        print(f"[+] Playlist loaded with {len(files)} tracks.")
        return files

    def play_track(self, index):
        if not 0 <= index < len(self.playlist):
            print("[!] Invalid track index.")
            return False

        mp3_file = self.playlist[index]
        song_title = os.path.splitext(os.path.basename(mp3_file))[0]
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
        while not self.stop_event.is_set():
            track_finished = self.play_track(self.current_index)
            
            if self.stop_event.is_set():
                break
                
            if self.skip_event.is_set():
                self.skip_event.clear()
                continue
                
            if track_finished:
                self.current_index += 1
                if self.current_index >= len(self.playlist):
                    if LOOP_PLAYLIST:
                        self.current_index = 0
                    else:
                        break

    def start_playback(self):
        if self.playback_thread and self.playback_thread.is_alive():
            print("[!] Playback already running.")
            return False

        print("[+] Starting playback loop.")
        self.stop_event.clear()
        self.skip_event.clear()
        self.playback_thread = threading.Thread(target=self.playback_loop)
        self.playback_thread.start()
        return True

    def stop_playback(self):
        print("[+] Stopping playback.")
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
        print("[+] Skipping to next track.")
        self.skip_event.set()
        self.current_index += 1
        if self.current_index >= len(self.playlist):
            self.current_index = 0

    def previous_track(self):
        print("[+] Going back to previous track.")
        self.skip_event.set()
        self.current_index -= 1
        if self.current_index < 0:
            self.current_index = len(self.playlist) - 1

# Instantiate PlaylistManager
playlist_manager = PlaylistManager(PLAYLIST_DIR)

# Flask routes
@app.route("/play", methods=["GET"])
def play():
    if playlist_manager.start_playback():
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