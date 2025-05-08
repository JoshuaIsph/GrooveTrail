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

#Define the base URL of the webapp
WEBAPP_URL = os.getenv("WEBSERVER_URL","NO")

# Initialize the TokenManager class to retrieve/manage access tokens
token_manager = TokenManager()

# Get the database URL from environment variables (injected by Docker Compose)
DATABASE_URL = os.getenv("DATABASE_URL")

UPLOAD_FOLDER = "/app/music"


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
@app.get("/health")
def health():
    return {"status": "ok"}

@app.get("/")
def root():
    """
    Root endpoint for health checking.
    Just returns a simple message indicating the server is running.
    """
    print("root ....")
    print(WEBAPP_URL+"hello")
    return {"message": "root"+WEBAPP_URL}

@app.get("/play/{playlist_id}")
def play(playlist_id: int):
    """
    Send a request to the playback service to start playing music for a specific playlist.
    """
    print(f"Starting to play playlist {playlist_id} ....")
    response = requests.post(f"{PLAYBACK_SERVICE_URL}/play?playlist_id={playlist_id}")
    if response.status_code == 200:
        return {"message": f"Playback started for playlist {playlist_id}"}
    return {"message": f"Failed to send play request for playlist {playlist_id}"}, 400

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
# Playlist Management 
# -------------------------------
@app.post("/playlist/{playlist_id}/start")
def start_playlist(playlist_id: int):
    try:
        conn = get_db_connection()
        cur = conn.cursor()

        # Check if the playlist already exists in the database
        cur.execute("SELECT COUNT(*) FROM playlists WHERE id = %s;", (playlist_id,))
        playlist_exists = cur.fetchone()[0] > 0

        if not playlist_exists:
            # Fetch and save the playlist if it doesn't exist
            if fetch_and_save_playlist(playlist_id, UPLOAD_FOLDER, WEBAPP_URL, conn):
                print(f"Playlist {playlist_id} fetched and saved successfully.")
            else:
                raise HTTPException(status_code=500, detail="Failed to fetch and save playlist")
        else:
            print(f"Playlist {playlist_id} already exists in the database. Skipping fetch.")

        # Send a play request to the music player
        playback_response = requests.post(f"{PLAYBACK_SERVICE_URL}/play", json={"playlist_id": playlist_id})
        if playback_response.status_code == 200:
            return {"message": f"Playlist {playlist_id} started successfully"}
        else:
            raise HTTPException(status_code=playback_response.status_code, detail="Failed to start playback")

    except Exception as e:
        print(f"[!] Error: {e}")
        raise HTTPException(status_code=500, detail="Internal server error")
    finally:
        cur.close()
        conn.close()

@app.delete("/playlist/{playlist_id}/delete")
def delete_playlist(playlist_id: int):
    """
    Deletes a playlist and removes all songs that are not associated with any other playlist.
    - Receives: `playlist_id` (int) - The ID of the playlist to delete.
    - Returns: A JSON object indicating the result of the deletion.
    """
    try:
        conn = get_db_connection()
        cur = conn.cursor()

        # Step 1: Delete the playlist from the playlist_song_association table
        cur.execute("DELETE FROM playlist_song_association WHERE playlist_id = %s;", (playlist_id,))

        # Step 2: Delete the playlist from the playlists table
        cur.execute("DELETE FROM playlists WHERE id = %s;", (playlist_id,))

        # Step 3: Find orphaned songs (songs not associated with any playlist)
        cur.execute("""
            DELETE FROM songs
            WHERE id NOT IN (
                SELECT DISTINCT song_id
                FROM playlist_song_association
            );
        """)

        conn.commit()
        cur.close()
        conn.close()

        return {"message": f"Playlist {playlist_id} and orphaned songs deleted successfully"}

    except Exception as e:
        print(f"Error deleting playlist {playlist_id}: {e}")
        raise HTTPException(status_code=500, detail="Failed to delete playlist")

@app.post("/playlist/{playlist_id}/addSong/{song_id}")
async def add_song_to_playlist(playlist_id: int, song_id: int, song_data: dict):
    """
    Endpoint to add a song to a playlist.
    - Downloads the MP3 file from the provided URL.
    - Saves the MP3 file to the UPLOAD_FOLDER.
    - Inserts the song metadata into the database.
    - Associates the song with the playlist.
    """
    try:
        # Extract the MP3 URL from the song data
        mp3_url = song_data.get("mp3_url")
        if not mp3_url:
            raise HTTPException(status_code=400, detail="MP3 URL is required for the song.")

        # Download the MP3 file
        try:
            mp3_response = requests.get(mp3_url, stream=True)
            if mp3_response.status_code == 200:
                # Save the MP3 file to the UPLOAD_FOLDER
                file_location = os.path.join(UPLOAD_FOLDER, f"{playlist_id}_{song_id}.mp3")
                with open(file_location, "wb") as mp3_file:
                    for chunk in mp3_response.iter_content(chunk_size=8192):
                        mp3_file.write(chunk)
                print(f"[+] MP3 file for song ID {song_id} saved to {file_location}.")
            else:
                raise HTTPException(status_code=mp3_response.status_code, detail="Failed to download MP3 file.")
        except Exception as e:
            print(f"[!] Error downloading MP3 for song ID {song_id}: {e}")
            raise HTTPException(status_code=500, detail=f"Error downloading MP3 for song ID {song_id}: {e}")

        # Save the song metadata and file path to the database
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute(
            "INSERT INTO songs (id, title, artist, file_path) VALUES (%s, %s, %s, %s) ON CONFLICT (id) DO NOTHING;",
            (song_id, song_data.get("title"), song_data.get("artist"), file_location)
        )
        cur.execute(
            "INSERT INTO playlist_song_association (playlist_id, song_id) VALUES (%s, %s) ON CONFLICT DO NOTHING;",
            (playlist_id, song_id)
        )
        conn.commit()
        cur.close()
        conn.close()

        return {"message": f"Song {song_id} successfully added to playlist {playlist_id}."}

    except Exception as e:
        print(f"Error adding song {song_id} to playlist {playlist_id}: {e}")
        raise HTTPException(status_code=500, detail="Internal server error")

@app.delete("/playlist/{playlist_id}/deleteSong/{song_id}")
def delete_song_from_playlist(playlist_id: int, song_id: int):
    """
    Deletes a specific song from a playlist.
    If the song is not associated with any other playlist, it is also deleted from the songs table.
    - Receives: `playlist_id` (int) - The ID of the playlist.
               `song_id` (int) - The ID of the song to delete.
    - Returns: A JSON object indicating the result of the deletion.
    """
    try:
        conn = get_db_connection()
        cur = conn.cursor()

        # Step 1: Remove the song from the playlist_song_association table
        cur.execute(
            "DELETE FROM playlist_song_association WHERE playlist_id = %s AND song_id = %s;",
            (playlist_id, song_id)
        )

        # Step 2: Check if the song is associated with any other playlist
        cur.execute(
            "SELECT COUNT(*) FROM playlist_song_association WHERE song_id = %s;",
            (song_id,)
        )
        association_count = cur.fetchone()[0]

        # Step 3: If the song is not associated with any other playlist, delete it from the songs table
        if association_count == 0:
            cur.execute("DELETE FROM songs WHERE id = %s;", (song_id,))

        conn.commit()
        cur.close()
        conn.close()

        return {"message": f"Song {song_id} deleted from playlist {playlist_id} successfully"}

    except Exception as e:
        print(f"Error deleting song {song_id} from playlist {playlist_id}: {e}")
        raise HTTPException(status_code=500, detail="Failed to delete song from playlist")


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
    # Toggle night mode on local database (TODO: syncronisierung with webapp)
    try:
        conn = get_db_connection()
        cur = conn.cursor()

        # Aktuellen Status auslesen
        cur.execute("SELECT status FROM nightmodes WHERE room_id = %s;", (room_id,))
        row = cur.fetchone()

        if row is None:
            print(f"Kein Eintrag für room_id {room_id} gefunden.")
            return

        current_status = row[0]

        # Status umdrehen (toggle)
        new_status = not current_status

        # Neuen Status speichern
        cur.execute("UPDATE nightmodes SET status = %s WHERE room_id = %s;", (new_status, room_id))
        conn.commit()

        print(f"Nightmode für room_id {room_id} erfolgreich auf {new_status} gesetzt.")

    except Exception as e:
        print(f"Fehler beim Toggeln von Nightmode: {e}")

    # Toggle night mode on webapp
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
def fetch_nightmode_status_info(room_id: str):
    try:
        # Token holen und API-Call machen
        token = token_manager.get_token()
        if not token:
            raise HTTPException(status_code=401, detail="Token konnte nicht abgerufen werden")

        response = requests.get(
            f"{WEBAPP_URL}/api/rooms/{room_id}",
            headers={
                'Content-Type': 'application/json',
                'Authorization': f'Bearer {token}'
            },
            timeout=5
        )

        if response.status_code != 200:
            raise HTTPException(status_code=response.status_code, detail="Fehlerhafte API-Antwort")

        response_json = response.json()

        # In die Datenbank speichern (insert oder update)
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute("SELECT id FROM nightmodes WHERE room_id = %s;", (room_id,))
        existing = cur.fetchone()

        if existing:
            cur.execute(
                "UPDATE nightmodes SET start_time=%s, end_time=%s, status=%s WHERE room_id=%s;",
                (response_json["nightStartTime"], response_json["nightEndTime"], response_json["nightModeEnabled"], room_id)
            )
            message = f"Status für room_id {room_id} wurde erfolgreich aktualisiert"
        else:
            cur.execute(
                "INSERT INTO nightmodes (start_time, end_time, status, room_id) VALUES (%s, %s, %s, %s);",
                (response_json["nightStartTime"], response_json["nightEndTime"], response_json["nightModeEnabled"], room_id)
            )
            message = f"Neuer NightMode-Eintrag für room_id {room_id} wurde erfolgreich hinzugefügt"

        conn.commit()

        # Ressourcen freigeben
        cur.close()
        conn.close()

        return {"nightModeEnabled": response_json["nightModeEnabled"], "source": "external_api"}

    except Exception as e:
        print("API-Fehler, versuche Datenbank:", e)

        # Fallback zur Datenbank
        try:
            conn = get_db_connection()
            cur = conn.cursor()
            cur.execute("SELECT status, start_time FROM nightmodes WHERE room_id = %s;", (room_id,))
            row = cur.fetchone()

            if row is not None:
                print("Status Nightmode aus der Datenbank geladen (Fallback).")
                return {"nightModeEnabled": row[0], "source": "database"}
            else:
                raise HTTPException(status_code=404, detail="Keine gültigen Daten gefunden")

        except Exception as db_error:
            print("Fehler beim Abrufen der Datenbankdaten:", db_error)
            raise HTTPException(status_code=500, detail="Interner Fehler (Fallback fehlgeschlagen)")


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
        # Token holen und API-Call machen
        token = token_manager.get_token()
        if not token:
            raise HTTPException(status_code=401, detail="Token konnte nicht abgerufen werden")

        response = requests.get(
            f"{WEBAPP_URL}/api/rooms/{room_id}",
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
        # In die Datenbank speichern (insert oder update)
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute("SELECT id FROM nightmodes WHERE room_id = %s;", (room_id,))
        existing = cur.fetchone()

        if existing:
            cur.execute(
                "UPDATE nightmodes SET start_time=%s, end_time=%s, status=%s WHERE room_id=%s;",
                (response_json["nightStartTime"], response_json["nightEndTime"], response_json["nightModeEnabled"], room_id)
            )
            message = f"Status für room_id {room_id} wurde erfolgreich aktualisiert"
        else:
            cur.execute(
                "INSERT INTO nightmodes (start_time, end_time, status, room_id) VALUES (%s, %s, %s, %s);",
                (response_json["nightStartTime"], response_json["nightEndTime"], response_json["nightModeEnabled"], room_id)
            )
            message = f"Neuer NightMode-Eintrag für room_id {room_id} wurde erfolgreich hinzugefügt"

        conn.commit()

        # Ressourcen freigeben
        cur.close()
        conn.close()

        return {"nightModeEnabled": response_json["nightModeEnabled"], "source": "external_api"}

    except Exception as e:
        print("Fehler beim Abrufen der Nightmode-Info:", e)
        raise HTTPException(status_code=500, detail="Interner Fehler")

@app.get("/nightmode-time-info/{room_id}")
def fetch_nightmode_time_info(room_id: str):
    try:
        # Zuerst den API-Call durchführen
        token = token_manager.get_token()
        if not token:
            raise HTTPException(status_code=401, detail="Token konnte nicht abgerufen werden")
        
        response = requests.get(
            f"{WEBAPP_URL}/api/rooms/{room_id}",
            headers={
                'Content-Type': 'application/json',
                'Authorization': f'Bearer {token}'
            },
            timeout=5
        )

        if response.status_code != 200:
            raise HTTPException(status_code=response.status_code, detail="Fehlerhafte API-Antwort")
        
        response_json = response.json()

        # In die Datenbank speichern (insert oder update)
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute("SELECT id FROM nightmodes WHERE room_id = %s;", (room_id,))
        existing = cur.fetchone()

        if existing:
            cur.execute(
                "UPDATE nightmodes SET start_time=%s, end_time=%s, status=%s WHERE room_id=%s;",
                (response_json["nightStartTime"], response_json["nightEndTime"], response_json["nightModeEnabled"], room_id)
            )
            message = f"Status für room_id {room_id} wurde erfolgreich aktualisiert"
        else:
            cur.execute(
                "INSERT INTO nightmodes (start_time, end_time, status, room_id) VALUES (%s, %s, %s, %s);",
                (response_json["nightStartTime"], response_json["nightEndTime"], response_json["nightModeEnabled"], room_id)
            )
            message = f"Neuer NightMode-Eintrag für room_id {room_id} wurde erfolgreich hinzugefügt"

        conn.commit()

        # Ressourcen freigeben
        cur.close()
        conn.close()

        # Rückgabe der API-Daten
        return {"nightStartTime": response_json["nightStartTime"], "nightEndTime": response_json["nightEndTime"], "source": "external_api"}
    
    except Exception as e:
        print("Fehler beim Abrufen der Nightmode-Time-Info von der API:", e)

        # Fallback zur Datenbank, falls der API-Call fehlschlägt
        try:
            conn = get_db_connection()
            cur = conn.cursor()
            cur.execute("SELECT start_time FROM nightmodes WHERE room_id = %s;", (room_id,))
            row = cur.fetchone()

            if row and row[0] is not None:  # Wenn in der Datenbank gültige Daten vorhanden sind
                print("Timed Nightmode aus der Datenbank geladen.")
                nightStartTime = row[0]
                return {"nightStartTime": str(nightStartTime), "source": "database"}
            else:
                raise HTTPException(status_code=404, detail="Keine gültigen Daten in der Datenbank gefunden")

        except Exception as db_error:
            print("Fehler beim Abrufen der Datenbankdaten:", db_error)
            raise HTTPException(status_code=500, detail="Interner Fehler (Fallback fehlgeschlagen)")


@app.get("/ecomode-info")
def fetch_ecomode_info():
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute("SELECT status FROM ecomodes;")
        row = cur.fetchone()

        if row:
            print("EcoMode-Info aus der Datenbank geladen.")
            return {"ecoModeEnabled": row[0], "source": "database"}

        else:
            print("TODO: Implement API call to fetch EcoMode info")
            #TODO

    except Exception as e:
        print("Fehler beim Abrufen der EcoMode-Info:", e)
        raise HTTPException(status_code=500, detail="Interner Fehler")

@app.put("/nightmode-times")
async def update_nightmode_times(request: Request):
    try:
        data = await request.json()
        room_id = data.get("room_id")
        start_time = data.get("start_time")
        end_time = data.get("end_time")

        if room_id is None:
            raise HTTPException(status_code=400, detail="room_id, start_time und end_time müssen angegeben werden")

        conn = get_db_connection()
        cur = conn.cursor()

        # Prüfen, ob der Eintrag existiert
        cur.execute("SELECT id FROM nightmodes WHERE room_id = %s;", (room_id,))
        existing_entry = cur.fetchone()

        if existing_entry:
            cur.execute(
                "UPDATE nightmodes SET start_time = %s, end_time = %s WHERE room_id = %s;",
                (start_time, end_time, room_id)
            )
            conn.commit()
            message = f"Start- und Endzeit für room_id {room_id} aktualisiert."
        else:
            cur.execute(
                "INSERT INTO nightmodes (start_time, end_time, status, room_id) VALUES (%s, %s, false, %s);",
                (start_time, end_time, room_id)
            )
            conn.commit()
            message = f"Neuer Eintrag mit Start- und Endzeit für room_id {room_id} erstellt."

        cur.close()
        conn.close()

        return {
            "message": message,
            "room_id": room_id,
            "start_time": start_time,
            "end_time": end_time
        }

    except Exception as e:
        print("Fehler beim Aktualisieren der Zeiten:", e)
        raise HTTPException(status_code=500, detail="Fehler beim Aktualisieren der Zeiten")

@app.put("/status-ecomode")
async def update_status_ecomode(request: Request):
    try:
        data = await request.json()
        status = data.get("status")

        if status is None:
            raise HTTPException(status_code=400, detail="Status muss angegeben werden")

        conn = get_db_connection()
        cur = conn.cursor()

        #Überprüfen, ob bereits ein Eintrag für den EcoMode existiert
        cur.execute("SELECT EXISTS (SELECT 1 FROM ecomodes);")
        has_entry = cur.fetchone()[0]

        if has_entry:
            #Update des Status
            cur.execute(
                """
                INSERT INTO songs (id, title, artist, duration_seconds, file_path)
                VALUES (%s, %s, %s, %s, %s)
                ON CONFLICT (id) DO NOTHING;
                """,
                (song_id, title, artist, duration, file_location)
            )

            # Step 4: Associate song with playlist
            cur.execute(
                """
                INSERT INTO playlist_song_association (playlist_id, song_id)
                VALUES (%s, %s)
                ON CONFLICT DO NOTHING;
                """,
                (playlist_id, song_id)
            )

        # Commit the database changes
        conn.commit()
        print(f"[+] Playlist {playlist_id} and its songs saved to DB.")

        return True

    except Exception as e:
        print(f"[!] Error fetching and saving playlist {playlist_id}: {e}")
        conn.rollback()
        return False

        print("Fehler beim Aktualisieren des EcoMode-Status:", e)
        raise HTTPException(status_code=500, detail="Fehler beim Aktualisieren")

@app.put("/next-timed-playback-times")
async def update_next_timed_playback_times(request: Request):
    try:
        data = await request.json()
        room_id = data.get("room_id")
        start_time = data.get("start_time")
        end_time = data.get("end_time")
        playlist_id = data.get("playlist_id")

        if room_id is None:
            raise HTTPException(status_code=400, detail="room_id, start_time, end_time und playlist_id müssen angegeben werden")

        conn = get_db_connection()
        cur = conn.cursor()

        # Prüfen, ob der Eintrag existiert
        cur.execute("SELECT id FROM timedplaybacks WHERE room_id = %s;", (room_id,))
        existing_entry = cur.fetchone()

        if existing_entry:
            cur.execute(
                "UPDATE timedplaybacks SET start_time = %s, end_time = %s, playlist_id = %s WHERE room_id = %s;",
                (start_time, end_time, playlist_id, room_id)
            )
            conn.commit()
            message = f"Start- und Endzeit für room_id {room_id} aktualisiert."
        else:
            cur.execute(
                "INSERT INTO timedplaybacks (start_time, end_time, room_id, playlist_id) VALUES (%s, %s, %s, %s);",
                (start_time, end_time, room_id, playlist_id)
            )
            conn.commit()
            message = f"Neuer Eintrag mit Start- und Endzeit für room_id {room_id} erstellt."

        cur.close()
        conn.close()

        return {
            "message": message,
            "room_id": room_id,
            "start_time": start_time,
            "end_time": end_time,
            "playlist_id": playlist_id
        }

    except Exception as e:
        print("Fehler beim Aktualisieren der Zeiten:", e)
        raise HTTPException(status_code=500, detail="Fehler beim Aktualisieren der Zeiten")


# -------------------------------
# WebApp Sync Endpoint
# -------------------------------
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
            return {
                "message": "Sync request sent successfully",
                "response": response.json()
            }
        else:
            return {
                "message": "Failed to sync with webapp",
                "status_code": response.status_code
            }, response.status_code
    except requests.RequestException as e:
        print("Error while sending sync request:", e)
        raise HTTPException(status_code=500, detail="Failed to connect to the webapp(not reached)")
    
@app.get("/fetch-playlist/{playlist_id}")
def fetch_and_save_playlist(playlist_id: int, upload_folder: str, webapp_url: str, conn):
    """
    Fetches a playlist from the webserver and saves it to the database with its songs.
    - Fetches the playlist and song data from the webserver.
    - Saves the playlist and songs to the database.
    - Downloads the MP3 files for the songs and saves them to the specified folder.

    Args:
        playlist_id (int): The ID of the playlist to fetch and save.
        upload_folder (str): The directory where MP3 files should be saved.
        webapp_url (str): The base URL of the web application from where the playlist is fetched.
        conn (psycopg2.extensions.connection): The database connection to execute SQL commands.

    Returns:
        bool: Returns True if the playlist was successfully fetched and saved.
    """
    try:
        # Fetch the playlist from the webserver
        response = requests.get(f"{webapp_url}/api/playlists/{playlist_id}")
        if response.status_code != 200:
            raise HTTPException(status_code=response.status_code, detail="Failed to fetch playlist")

        playlist_data = response.json()

        # Step 1: Insert the playlist into the database
        cur = conn.cursor()
        cur.execute(
            """
            INSERT INTO playlists (id, name, description, state)
            VALUES (%s, %s, %s, %s)
            ON CONFLICT (id) DO NOTHING;
            """,
            (
                playlist_data["id"],
                playlist_data["name"],
                playlist_data.get("description"),
                playlist_data.get("state"),
            )
        )

        # Step 2: Process each song and download its MP3 file
        for song in playlist_data.get("songs", []):
            title = song.get("title") or song.get("name")
            artist = song.get("artist", "Unknown Artist")
            song_id = song["id"]
            duration = song.get("duration_seconds", 0)
            mp3_url = song.get("mp3_url")

            # Skip if title or URL is missing
            if not title or not mp3_url:
                print(f"[!] Skipping song {song_id} (missing title or mp3_url)")
                continue

            # Download MP3
            try:
                mp3_response = requests.get(mp3_url, stream=True)
                if mp3_response.status_code == 200:
                    file_location = os.path.join(upload_folder, f"{playlist_id}_{song_id}.mp3")
                    with open(file_location, "wb") as f:
                        for chunk in mp3_response.iter_content(chunk_size=8192):
                            f.write(chunk)
                    print(f"[+] Downloaded MP3 for song {song_id} to {file_location}")
                else:
                    print(f"[!] Failed to download MP3 for song {song_id}: {mp3_response.status_code}")
                    continue
            except Exception as e:
                print(f"[!] Exception downloading MP3 for song {song_id}: {e}")
                continue

            # Step 3: Insert song metadata into the database
            cur.execute(
                """
                INSERT INTO songs (id, title, artist, duration_seconds, file_path)
                VALUES (%s, %s, %s, %s, %s)
                ON CONFLICT (id) DO NOTHING;
                """,
                (song_id, title, artist, duration, file_location)
            )

            # Step 4: Associate song with playlist
            cur.execute(
                """
                INSERT INTO playlist_song_association (playlist_id, song_id)
                VALUES (%s, %s)
                ON CONFLICT DO NOTHING;
                """,
                (playlist_id, song_id)
            )

        # Commit the database changes
        conn.commit()
        print(f"[+] Playlist {playlist_id} and its songs saved to DB.")

        return True

    except Exception as e:
        print(f"[!] Error fetching and saving playlist {playlist_id}: {e}")
        conn.rollback()
        return False
