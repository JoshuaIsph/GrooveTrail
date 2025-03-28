# api_manager.py
import requests
from fastapi import FastAPI

app = FastAPI()

# Define the base URL of the playback service
PLAYBACK_SERVICE_URL = "http://music_player:5000"  # This is the name of the playback container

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
