from flask import Flask, jsonify
import psycopg2
import threading
import time
import requests
from datetime import datetime
import os

app = Flask(__name__)

DB_URL = os.getenv("DATABASE_URL")
PLAYBACK_SERVICE_URL = os.getenv("PLAYBACK_URL", "http://playback:8000/play")

def get_playback_by_id(playback_id):
    conn = psycopg2.connect(DB_URL)
    cursor = conn.cursor()
    cursor.execute("SELECT id, play_time, media_url FROM playbacks WHERE id = %s AND played = FALSE", (playback_id,))
    row = cursor.fetchone()
    cursor.close()
    conn.close()
    return row


def trigger_playback(playback_id, media_url):
    try:
        print(f"[{datetime.now()}] Triggering playback for: {media_url}")
        response = requests.post(PLAYBACK_SERVICE_URL, json={"id": playback_id, "media_url": media_url})
        print(f"Response: {response.status_code} {response.text}")
    except Exception as e:
        print(f"Error triggering playback: {e}")
  

def schedule_playback(playback_id):
    row = get_playback_by_id(playback_id)
    if not row:
        print(f"No scheduled playback found for ID {playback_id}")
        return

    _id, play_time, media_url = row
    now = datetime.now()
    delay = (play_time - now).total_seconds()

    if delay <= 0:
        print(f"Playback ID {playback_id} is overdue or now – triggering immediately.")
        threading.Thread(target=trigger_playback, args=(_id, media_url)).start()
    else:
        print(f"Scheduling playback ID {playback_id} in {delay:.2f} seconds at {play_time}")
        threading.Timer(delay, trigger_playback, args=(_id, media_url)).start()

@app.route("/schedule/<int:playback_id>", methods=["POST"])
def schedule_endpoint(playback_id):
    threading.Thread
