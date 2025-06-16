# =======================
# Imports and App Setup
# =======================
from flask import Flask, jsonify
import psycopg2
import threading
import requests
from datetime import datetime
import os
from datetime import timezone

app = Flask(__name__)

# =======================
# Configuration
# =======================

API_URL = os.getenv("API_PLAYBACK_URL", "http://localhost:8000")
DB_URL = os.getenv("DATABASE_URL")

# =======================
# Timer Tracking
# =======================

scheduled_timers = {}  # Maps "timed_<id>" or "night_<id>" to {"start": Timer, "stop": Timer}

# =======================
# Database Access Helpers
# =======================

from datetime import timezone
from datetime import timedelta


def get_playback_by_id(playback_id):
    from datetime import timezone
    print(f"DB_URL: {DB_URL}")
    print(f"Looking for playback_id: {playback_id} (type: {type(playback_id)})")
    with psycopg2.connect(DB_URL) as conn:
        with conn.cursor() as cursor:
            cursor.execute("""
                SELECT start_time, end_time, playlist_id
                FROM timedplaybacks
                WHERE id = %s
            """, (playback_id,))
            row = cursor.fetchone()
            print(f"Query result: {row}")
            if row:
                start_time, end_time, playlist_id = row
                start_time = start_time.replace(tzinfo=timezone.utc)
                end_time = end_time.replace(tzinfo=timezone.utc)
                return (start_time, end_time, playlist_id)
    return None

def get_nightmode_by_id(nightmode_id):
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
    if row:
        start_time, end_time, playlist_id = row
        # Convert naive datetimes to UTC-aware
        start_time = start_time.replace(tzinfo=timezone.utc)
        end_time = end_time.replace(tzinfo=timezone.utc)
        return (start_time, end_time, playlist_id)
    return None

# =======================
# Playback Control Helpers
# =======================

def trigger_playback(playlist_id):
    try:
        print(f"[{datetime.now()}] Starting playback for playlist {playlist_id}")
        response = requests.post(f"{API_URL}/playlist/{playlist_id}/start")
        if response.status_code == 200:
            print(f"Playback started successfully for playlist {playlist_id}")
        else:
            print(f"Failed to start playback: {response.status_code} {response.text}")
            # Retry logic can be added here if needed
        print(f"Start response: {response.status_code} {response.text}")
    except Exception as e:
        print(f"Error starting playback: {e}")

def stop_playback(playlist_id):
    try:
        print(f"[{datetime.now()}] Stopping playback for playlist {playlist_id}")
        response = requests.get(f"{API_URL}/playlist/{playlist_id}/stop")  # changed from POST to GET
        print(f"Stop response: {response.status_code} {response.text}")
    except Exception as e:
        print(f"Error stopping playback: {e}")

# =======================
# Scheduling Logic
# =======================

def schedule_playback(start_time, end_time, playlist_id, key=None):
    print(f"Scheduling playback for playlist {playlist_id} from {start_time} to {end_time}")
    
    now = datetime.now(timezone.utc) + timedelta(hours=2)
    print(f"Current time: {now}")
    start_delay = (start_time - now).total_seconds()
    stop_delay = (end_time - now).total_seconds()
    print(f"Start delay: {start_delay:.2f} seconds")
    print(f"Stop delay: {stop_delay:.2f} seconds")

    timers = {}

    if start_delay <= 0:
        print("Playback is overdue or now – starting immediately.")
        threading.Thread(target=trigger_playback, args=(playlist_id,)).start()
    else:
        print(f"Scheduling START in {start_delay:.2f} seconds at {start_time}")
        start_timer = threading.Timer(start_delay, trigger_playback, args=(playlist_id,))
        start_timer.start()
        timers["start"] = start_timer

    if stop_delay > 0:
        print(f"Scheduling STOP in {stop_delay:.2f} seconds at {end_time}")
        stop_timer = threading.Timer(stop_delay, stop_playback, args=(playlist_id,))
        stop_timer.start()
        timers["stop"] = stop_timer
    else:
        print("End time has already passed.")

    if key is not None:
        scheduled_timers[key] = timers

# =======================
# Flask Endpoints
# =======================

@app.route("/schedule/timed-playback/<int:playback_id>", methods=["POST"])
def schedule_endpoint(playback_id):
    print(f"Scheduling playback for ID {playback_id}")
    key = f"timed_{playback_id}"
    if key in scheduled_timers:
        print(f"Playback {playback_id} is already scheduled.")
        return jsonify({"status": "already scheduled", "playback_id": playback_id}), 409
    row = get_playback_by_id(playback_id)
    if not row:
        return jsonify({"error": "Playback not found"}), 404

    start_time, end_time, playlist_id = row
    if start_time < datetime.now(timezone.utc) + timedelta(hours=2):
        print("time has already passed")
        return jsonify({"error": "Start time has already passed"}), 400
    threading.Thread(target=schedule_playback, args=(start_time, end_time, playlist_id, key)).start()
    return jsonify({
        "status": "scheduled",
        "playback_id": playback_id,
        "playlist_id": playlist_id,
        "start_time": start_time.isoformat(),
        "end_time": end_time.isoformat()
    }),200

@app.route("/schedule/nightmode/<int:nightmode_id>", methods=["POST"])
def schedule_nightmode_from_db(nightmode_id):
    key = f"night_{nightmode_id}"
    if key in scheduled_timers:
        print(f"Nightmode {nightmode_id} is already scheduled.")
        return jsonify({"status": "already scheduled", "id": nightmode_id}), 409

    row = get_nightmode_by_id(nightmode_id)
    if not row:
        return jsonify({"error": "Nightmode not found"}), 404

    start_time, end_time, playlist_id = row

    print(f"Scheduling nightmode {nightmode_id} using playlist {playlist_id}")
    threading.Thread(target=schedule_playback, args=(start_time, end_time, playlist_id, key)).start()

    return jsonify({
        "status": "nightmode scheduled",
        "id": nightmode_id,
        "playlist_id": playlist_id,
        "start_time": start_time.isoformat(),
        "end_time": end_time.isoformat()
    })

@app.route("/schedule/timed-playback/<int:playback_id>", methods=["DELETE"])
def delete_scheduled_playback(playback_id):
    key = f"timed_{playback_id}"
    timers = scheduled_timers.pop(key, None)

    if timers:
        if "start" in timers:
            timers["start"].cancel()
        if "stop" in timers:
            timers["stop"].cancel()
        print(f"Cancelled timers for playback {playback_id}")

        # Do NOT stop playback here!
        return jsonify({"status": "cancelled", "playback_id": playback_id})
    else:
        return jsonify({"status": "not found or already triggered", "playback_id": playback_id}), 404

@app.route("/schedule/nightmode/<int:nightmode_id>", methods=["DELETE"])
def delete_scheduled_nightmode(nightmode_id):
    key = f"night_{nightmode_id}"
    timers = scheduled_timers.pop(key, None)

    if timers:
        if "start" in timers:
            timers["start"].cancel()
        if "stop" in timers:
            timers["stop"].cancel()
        print(f"Cancelled nightmode timers for ID {nightmode_id}")

        # Do NOT stop playback here!
        return jsonify({"status": "nightmode cancelled", "id": nightmode_id})
    else:
        return jsonify({"status": "not found or already triggered", "id": nightmode_id}), 404
# =======================
# Main Entrypoint
# =======================

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=6000)
