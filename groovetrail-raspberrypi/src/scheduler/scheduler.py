# =======================
# Imports and App Setup
# =======================
from flask import Flask, jsonify
import psycopg2
import threading
import requests
from datetime import datetime
import os

app = Flask(__name__)

# =======================
# Configuration
# =======================
DB_URL = os.getenv("DATABASE_URL")
PLAYBACK_URL = os.getenv("PLAYBACK_URL", "http://playback:8000")
START_ENDPOINT = f"{PLAYBACK_URL}/play"
STOP_ENDPOINT = f"{PLAYBACK_URL}/stop"

# =======================
# Database Access Helpers
# =======================

def get_playback_by_id(playback_id):
    """
    Fetch playback schedule by ID from the 'timed_playback' table.
    Returns (start_time, end_time, playlist_id) tuple or None.
    """
    conn = psycopg2.connect(DB_URL)
    cursor = conn.cursor()
    cursor.execute("""
        SELECT start_time, end_time, playlist_id
        FROM timed_playback
        WHERE id = %s
    """, (playback_id,))
    row = cursor.fetchone()
    cursor.close()
    conn.close()
    return row

def get_nightmode_by_id(nightmode_id):
    """
    Fetch nightmode schedule by ID from the 'nightmode' table.
    Returns (start_time, end_time, playlist_id) tuple or None.
    """
    conn = psycopg2.connect(DB_URL)
    cursor = conn.cursor()
    cursor.execute("""
        SELECT start_time, end_time, playlist_id
        FROM nightmode
        WHERE id = %s
    """, (nightmode_id,))
    row = cursor.fetchone()
    cursor.close()
    conn.close()
    return row

# =======================
# Playback Control Helpers
# =======================

def trigger_playback(playlist_id):
    """
    Send a POST request to the playback service to start playback for a playlist.
    """
    try:
        print(f"[{datetime.now()}] ▶️ Starting playback for playlist {playlist_id}")
        payload = {"playlist_id": playlist_id}
        response = requests.post(START_ENDPOINT, json=payload)
        print(f"Start response: {response.status_code} {response.text}")
    except Exception as e:
        print(f"Error starting playback: {e}")

def stop_playback(playlist_id):
    """
    Send a POST request to the playback service to stop playback for a playlist.
    """
    try:
        print(f"[{datetime.now()}] ⏹ Stopping playback for playlist {playlist_id}")
        payload = {"playlist_id": playlist_id}
        response = requests.post(STOP_ENDPOINT, json=payload)
        print(f"Stop response: {response.status_code} {response.text}")
    except Exception as e:
        print(f"Error stopping playback: {e}")

# =======================
# Scheduling Logic
# =======================

def schedule_playback(start_time, end_time, playlist_id):
    """
    Schedule playback to start and stop at the given times.
    Uses threading.Timer for delayed execution.
    """
    now = datetime.now()
    start_delay = (start_time - now).total_seconds()
    stop_delay = (end_time - now).total_seconds()

    if start_delay <= 0:
        print(f"Playback is overdue or now – starting immediately.")
        threading.Thread(target=trigger_playback, args=(playlist_id,)).start()
    else:
        print(f"Scheduling START in {start_delay:.2f} seconds at {start_time}")
        threading.Timer(start_delay, trigger_playback, args=(playlist_id,)).start()

    if stop_delay > 0:
        print(f"Scheduling STOP in {stop_delay:.2f} seconds at {end_time}")
        threading.Timer(stop_delay, stop_playback, args=(playlist_id,)).start()
    else:
        print(f"End time has already passed.")

# =======================
# Flask Endpoints
# =======================

@app.route("/schedule/<int:playback_id>", methods=["POST"])
def schedule_endpoint(playback_id):
    """
    API endpoint to schedule a timed playback by ID.
    """
    row = get_playback_by_id(playback_id)
    if not row:
        return jsonify({"error": "Playback not found"}), 404

    start_time, end_time, playlist_id = row
    threading.Thread(target=schedule_playback, args=(start_time, end_time, playlist_id)).start()
    return jsonify({
        "status": "scheduled",
        "playback_id": playback_id,
        "playlist_id": playlist_id,
        "start_time": start_time.isoformat(),
        "end_time": end_time.isoformat()
    })

@app.route("/schedule/nightmode/<int:nightmode_id>", methods=["POST"])
def schedule_nightmode_from_db(nightmode_id):
    """
    API endpoint to schedule a nightmode playback by ID.
    """
    row = get_nightmode_by_id(nightmode_id)
    if not row:
        return jsonify({"error": "Nightmode not found"}), 404

    start_time, end_time, playlist_id = row

    print(f"Scheduling nightmode {nightmode_id} from DB using playlist '{playlist_id}'")
    threading.Thread(target=schedule_playback, args=(start_time, end_time, playlist_id)).start()

    return jsonify({
        "status": "nightmode scheduled",
        "id": nightmode_id,
        "playlist_id": playlist_id,
        "start_time": start_time.isoformat(),
        "end_time": end_time.isoformat()
    })

# =======================
# Main Entrypoint
# =======================

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000)
