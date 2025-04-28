import os
import psycopg2
import requests
from fastapi import FastAPI, HTTPException, Request
from typing import List

from token_manager import TokenManager  # Custom module to handle token retrieval/management

app = FastAPI()  # Initialize the FastAPI app instance

# -------------------------------
# Configuration Constants
# -------------------------------

# Base URL for the music playback service (likely another container in Docker Compose)
PLAYBACK_SERVICE_URL = "http://music_player:5000"

# Base URL for the frontend web application
WEBAPP_URL = "http://192.168.8.112:8080"

# Initialize the TokenManager class to retrieve/manage access tokens
token_manager = TokenManager()

# Get the database URL from environment variables (injected by Docker Compose)
DATABASE_URL = os.getenv("DATABASE_URL")


# -------------------------------
# Helper Functions
# -------------------------------

def get_db_connection():
    """
    Establish and return a new PostgreSQL database connection using the DATABASE_URL.
    This function is reused for all DB-related operations to ensure fresh connections.
    """
    conn = psycopg2.connect(DATABASE_URL)
    return conn


# -------------------------------
# Raspberry Pi - Exposed Endpoints
# -------------------------------

# -------------------------------
# Endpoints to control the music playback
# -------------------------------
@app.get("/")
def root():
    """
    Root endpoint for health checking.
    Just returns a simple message indicating the server is running.
    """
    print("root ....")
    return {"message": "root"}

@app.get("/play")
def play():
    """
    Send a request to the playback service to start playing music.
    """
    print("starting to play ....")
    response = requests.get(f"{PLAYBACK_SERVICE_URL}/play")
    if response.status_code == 200:
        return {"message": "Playback started"}
    return {"message": "Failed to send play to music_player"}, 400

@app.get("/stop")
def stop():
    """
    Send a request to the playback service to stop playing music.
    """
    response = requests.get(f"{PLAYBACK_SERVICE_URL}/stop")
    if response.status_code == 200:
        return {"message": "Playback stopped"}
    return {"message": "Failed to stop playback"}, 400

@app.get("/next")
def next_track():
    """
    Send a request to skip to the next track.
    """
    response = requests.get(f"{PLAYBACK_SERVICE_URL}/next")
    if response.status_code == 200:
        return {"message": "Next track"}
    return {"message": "Failed to skip to next track"}, 400


# -------------------------------
# Night Mode and Eco Mode Management into the database
# -------------------------------

@app.put("/status-nightmode")
async def update_status_nightmode(request: Request):
    """
    Update or insert the night mode status for a given room.
    If an entry exists, it updates it; otherwise, it creates a new one.
    """
    try:
        data = await request.json()
        room_id = data.get("room_id")
        status = data.get("status")

        if room_id is None or status is None:
            raise HTTPException(status_code=400, detail="room_id und status müssen angegeben werden")

        conn = get_db_connection()
        cur = conn.cursor()

        # Check if nightmode entry for this room already exists
        cur.execute("SELECT id FROM nightmodes WHERE room_id = %s;", (room_id,))
        existing_entry = cur.fetchone()

        if existing_entry:
            # Update existing entry
            cur.execute("UPDATE nightmodes SET status = %s WHERE room_id = %s;", (status, room_id))
            message = f"Status für room_id {room_id} wurde erfolgreich aktualisiert"
        else:
            # Create a new entry
            cur.execute("INSERT INTO nightmodes (start_time, end_time, status, room_id) VALUES (NULL, NULL, %s, %s);", (status, room_id))
            message = f"Neuer NightMode-Eintrag für room_id {room_id} wurde erfolgreich hinzugefügt"

        conn.commit()
        cur.close()
        conn.close()

        return {
            "message": message,
            "room_id": room_id,
            "new_status": status
        }

    except Exception as e:
        print("Fehler beim Aktualisieren des NightMode-Status:", e)
        raise HTTPException(status_code=500, detail="Fehler beim Aktualisieren")

@app.put("/status-ecomode")
async def update_status_ecomode(request: Request):
    """
    Update the eco mode status globally.
    Ensures that at least one entry exists and either updates or creates it.
    """
    try:
        data = await request.json()
        status = data.get("status")

        if status is None:
            raise HTTPException(status_code=400, detail="Status muss angegeben werden")

        conn = get_db_connection()
        cur = conn.cursor()

        # Check if any eco mode status entry exists
        cur.execute("SELECT EXISTS (SELECT 1 FROM ecomodes);")
        has_entry = cur.fetchone()[0]

        if has_entry:
            # Update existing status
            cur.execute("UPDATE ecomodes SET status = %s;", (status,))
            message = "EcoMode-Status wurde erfolgreich aktualisiert"
        else:
            # Insert new status
            cur.execute("INSERT INTO ecomodes (status) VALUES (%s);", (status,))
            message = "Neuer EcoMode-Eintrag wurde erfolgreich hinzugefügt"

        conn.commit()
        cur.close()
        conn.close()

        return {
            "message": message,
            "new_status": status
        }

    except Exception as e:
        print("Fehler beim Aktualisieren des EcoMode-Status:", e)
        raise HTTPException(status_code=500, detail="Fehler beim Aktualisieren")


# -------------------------------
# Playlist Management (Mock Endpoints)
# -------------------------------

@app.post("/playlist/{playlist_id}/start")
def start_playlist(playlist_id: int):
    """
    Mock endpoint to start playing a specific playlist.
    """
    print(f"Starting playlist with ID {playlist_id}...")
    return {"message": f"Playlist {playlist_id} started successfully"}

@app.delete("/playlist/{playlist_id}/delete")
def delete_playlist(playlist_id: int):
    """
    Mock endpoint to delete a specific playlist.
    """
    print(f"Deleting playlist with ID {playlist_id}...")
    return {"message": f"Playlist {playlist_id} deleted successfully"}

@app.post("/playlist/{playlist_id}/addSong/{song_id}")
async def add_song_to_playlist(playlist_id: int, song_id: int, file: UploadFile = File(...)):
    """
    Endpoint, um eine MP3-Datei zu empfangen und sie in einen Ordner zu speichern.
    """
    # Überprüfen, ob der Dateityp korrekt ist
    if not file.filename.endswith(".mp3"):
        raise HTTPException(status_code=400, detail="Nur MP3-Dateien erlaubt.")
    
    # Speicherpfad
    file_location = os.path.join(UPLOAD_FOLDER, f"{playlist_id}_{song_id}_{file.filename}")

    # Datei speichern
    with open(file_location, "wb") as buffer:
        shutil.copyfileobj(file.file, buffer)

    print(f"Song {file.filename} (ID: {song_id}) wurde zu Playlist {playlist_id} hinzugefügt.")
    return {"message": f"Song {song_id} zur Playlist {playlist_id} erfolgreich hinzugefügt."}

@app.delete("/playlist/{playlist_id}/deleteSong/{song_id}")
def delete_song_from_playlist(playlist_id: int, song_id: int):
    """
    Mock endpoint to remove a song from a specific playlist.
    """
    print(f"Deleting song with ID {song_id} from playlist with ID {playlist_id}...")
    return {"message": f"Song {song_id} deleted from playlist {playlist_id} successfully"}


# -------------------------------
# WebApp Connection Endpoints
# -------------------------------

@app.get("/play-webapp")
def play_webapp():
    """
    Send a request to the webapp to start playback.
    Used to control the frontend application remotely.
    """
    print("send play ....")
    response_webapp = requests.get(f"{WEBAPP_URL}/play")
    if response_webapp.status_code == 200:
        return {"message": "Play sent to webapp"}
    return {"message": "Failed to send play to webapp"}, 400

@app.get("/toggle-night-mode")
def toggle_night_mode(room_id: str):
    """
    Remotely toggle night mode for a specific room through the webapp's API.
    Requires a valid token from the TokenManager.
    """
    token = token_manager.get_token()

    if not token:
        raise HTTPException(status_code=401, detail="Token konnte nicht abgerufen werden")

    try:
        response = requests.get(
            f"{WEBAPP_URL}/api/rooms/{room_id}/toggle-night-mode",
            headers={
                'Content-Type': 'application/json',
                'Authorization': f'Bearer {token}'
            },
            timeout=5
        )

        print(f"Nightmode-Toggle Response: {response.status_code}")
        print(response.text)

        if response.status_code == 401:
            raise HTTPException(status_code=401, detail="Token ungültig oder abgelaufen")

        return {"status": "success", "response_code": response.status_code}

    except requests.exceptions.RequestException as e:
        print("Fehler bei Anfrage an Nightmode-Service:", e)
        raise HTTPException(status_code=500, detail="Interner Verbindungsfehler")

@app.get("/nightmode-status-info/{room_id}")
def fetch_nightmode_info(room_id: str):
    """
    Fetch the current night mode status for a given room.
    - Tries the local database first for fast access.
    - If not found, fetches from the external webapp API and saves the result locally.
    """
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute("SELECT status FROM nightmodes WHERE room_id = %s;", (room_id,))
        row = cur.fetchone()

        if row:
            print("Status Nightmode aus der Datenbank geladen.")
            return {"nightModeEnabled": row[0], "source": "database"}

        else:
            # No entry found in local DB, fetch from external WebApp
            token = token_manager.get_token()
            if not token:
                raise HTTPException(status_code=401, detail="Token konnte nicht abgerufen werden")

            response = requests.get(
                f"{WEBAPP_URL}/api/rooms/{room_id}/toggle-night-mode",
                headers={
                    'Content-Type': 'application/json',
                    'Authorization': f'Bearer {token}'
                },
                timeout=5
            )

            if response.status_code != 200:
                raise HTTPException(status_code=response.status_code, detail="Fehlerhafte API-Antwort")

            response_json = response.json()

            # Save the fetched status into the database for future faster access
            cur.execute(
                "INSERT INTO nightmodes (start_time, end_time, status, room_id) VALUES (NULL, NULL, %s, %s);",
                (response_json["nightModeEnabled"], room_id)
            )
            conn.commit()

            return {"nightModeEnabled": response_json["nightModeEnabled"], "source": "external_api"}

    except Exception as e:
        print("Fehler beim Abrufen der Nightmode-Info:", e)
        raise HTTPException(status_code=500, detail="Interner Fehler")
    
    
@app.get("/sync")
def sync_with_webapp():
    """
    Mock endpoint to send a sync request to the webapp.
    - Sends a GET request to the `/sync` endpoint of the webapp.
    - Returns the response from the webapp or an error message if the request fails.
    """
    print("Sending sync request to the webapp...")
    try:
        response = requests.get(f"{WEBAPP_URL}/sync", timeout=5)
        if response.status_code == 200:
            return {"message": "Sync request sent successfully", "response": response.json()}
        else:
            return {"message": "Failed to sync with webapp", "status_code": response.status_code}, response.status_code
    except requests.exceptions.RequestException as e:
        print("Error while sending sync request:", e)
        raise HTTPException(status_code=500, detail="Failed to connect to the webapp")
