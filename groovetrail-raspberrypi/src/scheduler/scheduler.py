from flask import Flask, jsonify
import psycopg2
import threading
import time
import requests
from datetime import datetime
import os

app = Flask(__name__)

DB_URL = os.getenv("DATABASE_URL")
PLAYBACK_URL = os.getenv("PLAYBACK_URL", "http://playback:8000")
START_ENDPOINT = f"{PLAYBACK_URL}/play"
STOP_ENDPOINT = f"{PLAYBACK_URL}/stop"

def get_playback_by_id(playback_id):
    conn = psycopg2.connect(DB_URL)
    cursor = conn.cursor()
    cursor.execute("""
        SELECT id, start_time, end_time, room_id, playlist_id
        FROM timed_playback
        WHERE id = %s
    """, (playback_id,))
    row = cursor.fetchone()
    cursor.close()
    conn.close()
    return row

def trigger_playback(playback_id, start_time, end_time, room_id, playlist_id):
    try:
        print(f"[{datetime.now()}] ▶️ Starting playback for playlist {playlist_id} in room {room_id}")
        payload = {
            "id": playback_id,
            "start_time": start_time.isoformat(),
            "end_time": end_time.isoformat(),
            "room_id": room_id,
            "playlist_id": playlist_id
        }
        response = requests.post(START_ENDPOINT, json=payload)
        print(f"Start response: {response.status_code} {response.text}")
    except Exception as e:
        print(f"Error starting playback: {e}")

def stop_playback(playback_id, start_time, end_time, room_id, playlist_id):
    try:
        print(f"[{datetime.now()}] ⏹ Stopping playback for playlist {playlist_id} in room {room_id}")
        payload = {
            "id": playback_id,
            "start_time": start_time.isoformat(),
            "end_time": end_time.isoformat(),
            "room_id": room_id,
            "playlist_id": playlist_id
        }
        response = requests.post(STOP_ENDPOINT, json=payload)
        print(f"Stop response: {response.status_code} {response.text}")
    except Exception as e:
        print(f"Error stopping playback: {e}")

def schedule_playback(playback_id):
    row = get_playback_by_id(playback_id)
    if not row:
        print(f"No playback found for ID {playback_id}")
        return

    _id, start_time, end_time, room_id, playlist_id = row
    now = datetime.now()

    start_delay = (start_time - now).total_seconds()
    stop_delay = (end_time - now).total_seconds()

    if start_delay <= 0:
        print(f"Playback ID {_id} is overdue or now – starting immediately.")
        threading.Thread(target=trigger_playback, args=(_id, start_time, end_time, room_id, playlist_id)).start()
    else:
        print(f"Scheduling START for playback ID {_id} in {start_delay:.2f} seconds at {start_time}")
        threading.Timer(start_delay, trigger_playback, args=(_id, start_time, end_time, room_id, playlist_id)).start()

    if stop_delay > 0:
        print(f"Scheduling STOP for playback ID {_id} in {stop_delay:.2f} seconds at {end_time}")
        threading.Timer(stop_delay, stop_playback, args=(_id, start_time, end_time, room_id, playlist_id)).start()
    else:
        print(f"End time for playback ID {_id} has already passed.")

@app.route("/schedule/<int:playback_id>", methods=["POST"])
def schedule_endpoint(playback_id):
    threading.Thread(target=schedule_playback, args=(playback_id,)).start()
    return jsonify({"status": "scheduled", "playback_id": playback_id})

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000)
