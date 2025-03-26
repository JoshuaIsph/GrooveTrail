import os
import psycopg2
import requests
from fastapi import FastAPI
from typing import List

app = FastAPI()

# Define the base URL of the playback service
PLAYBACK_SERVICE_URL = "http://music_player:5000"  # This is the name of the playback container

# Get the DATABASE_URL environment variable (set in Docker Compose)
DATABASE_URL = os.getenv("DATABASE_URL")

#2 Function to connect to PostgreSQL using DATABASE_URL
def get_db_connection():
    conn = psycopg2.connect(DATABASE_URL)
    return conn

# Endpoint to fetch all speakers
@app.get("/speakers")
def get_speakers():
    conn = get_db_connection()
    cur = conn.cursor()
    cur.execute("SELECT * FROM speaker;")
    speakers = cur.fetchall()
    cur.close()
    conn.close()

    # Format the results as a list of dictionaries
    speaker_list = [{"id": speaker[0], "mac_address": speaker[1], "name": speaker[2]} for speaker in speakers]
    return {"speakers": speaker_list}
@app.get("/")
def root():
    print("root ....")
    return {"message": "root"}

@app.get("/play")
def play():
    print("starting to play ....")
    response = requests.get(f"{PLAYBACK_SERVICE_URL}/play")
    if response.status_code == 200:
        return {"message": "Playback started"}
    return {"message": "Failed to start playback"}, 400

@app.get("/stop")
def stop():
    response = requests.get(f"{PLAYBACK_SERVICE_URL}/stop")
    if response.status_code == 200:
        return {"message": "Playback stopped"}
    return {"message": "Failed to stop playback"}, 400

@app.get("/next")
def next_track():
    response = requests.get(f"{PLAYBACK_SERVICE_URL}/next")
    if response.status_code == 200:
        return {"message": "Next track"}
    return {"message": "Failed to skip to next track"}, 400

@app.get("/previous")
def previous_track():
    response = requests.get(f"{PLAYBACK_SERVICE_URL}/previous")
    if response.status_code == 200:
        return {"message": "Previous track"}
    return {"message": "Failed to go to previous track"}, 400
