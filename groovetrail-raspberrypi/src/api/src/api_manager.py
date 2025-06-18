import os
import psycopg2
import requests
from fastapi import FastAPI, HTTPException, Request
from fastapi.responses import JSONResponse
from typing import List
from fastapi.responses import PlainTextResponse
import time  # Import the time module for sleep function
from datetime import datetime, date, timedelta  # Import datetime for time parsing

from token_manager import TokenManager  # Custom module to handle token retrieval/management

import logging
import sys


from fastapi import FastAPI

app = FastAPI()


LOG_TO_FILE = os.getenv("LOG_TO_FILE", "1") == "1"  # Standardmäßig aktiv

# Optional: stdout/stderr auf Logger umleiten – nur wenn LOG_TO_FILE aktiv
if LOG_TO_FILE:
    # Basis-Konfiguration für Root-Logger
    logging.basicConfig(
        filename="/var/log/groovetrail/groovetrail.log",
        level=logging.INFO,
        format='[api] %(asctime)s - %(levelname)s - %(message)s',
    )

    logger = logging.getLogger()

    # Formatter für manuelle Handler
    formatter = logging.Formatter('[api] %(asctime)s - %(levelname)s - %(message)s')

    # Uvicorn-spezifische Logger explizit konfigurieren
    for uvicorn_logger in ["uvicorn", "uvicorn.error", "uvicorn.access"]:
        handler = logging.FileHandler("/var/log/groovetrail/groovetrail.log")
        handler.setFormatter(formatter)
        uv_logger = logging.getLogger(uvicorn_logger)
        uv_logger.handlers = []
        uv_logger.addHandler(handler)
        uv_logger.setLevel(logging.INFO)


    # stdout und stderr umleiten
    class PrintLogger:
        def __init__(self, logger):
            self.logger = logger

        def write(self, message):
            if message.strip():
                self.logger.info(message.strip())

        def flush(self):
            pass


    sys.stdout = PrintLogger(logger)
    sys.stderr = PrintLogger(logger)

app = FastAPI()  # Initialize the FastAPI app instance

# -------------------------------
# Configuration Constants
# -------------------------------

# Base URL for the music playback service (likely another container in Docker Compose)
PLAYBACK_SERVICE_URL = "http://music_player:5000"
BLE_MANAGER_URL = "http://groovetrail-ble:8000"

# Define the base URL of the webapp
WEBAPP_URL = os.getenv("WEBSERVER_URL", "NO")

# Define path to the log file
LOG_FILE_PATH = "/var/log/groovetrail/groovetrail.log"

LOCALHOST_URL = "http://localhost:8000"
# Initialize the TokenManager class to retrieve/manage access tokens
token_manager = TokenManager()

# Get the database URL from environment variables (injected by Docker Compose)
DATABASE_URL = os.getenv("DATABASE_URL")

UPLOAD_FOLDER = "/app/music"

RASPI_ID = os.getenv("CONFIG_ID", "NO")

SCHEDULE_URL = os.getenv("SCHEDULE_URL", "http://groovetrail-scheduler:6000/schedule/timed-playback")

current_playlist_id_cache = None  # Globale Variable zum Zwischenspeichern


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


# Endpoint to fetch log file content from today
@app.get("/logs", response_class=PlainTextResponse)
def read_log_file():
    if not os.path.exists(LOG_FILE_PATH):
        raise HTTPException(status_code=404, detail="Logdatei nicht gefunden.")

    try:
        with open(LOG_FILE_PATH, "r") as f:
            return f.read()
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


# Endpoint to fetch all speakers
@app.get("/speakers")
def get_speakers():
    conn = get_db_connection()
    cur = conn.cursor()
    cur.execute("SELECT * FROM speaker;")
    speakers = cur.fetchall()
    cur.close()
    conn.close()


# -------------------------------
# Raspberry Pi - Exposed Endpoints
# -------------------------------
def is_currently_in_night_mode(cur) -> bool:
    cur.execute("""
        SELECT start_time, end_time FROM nightmodes
        WHERE status = TRUE;
    """)
    night_modes = cur.fetchall()

    if not night_modes:
        return False

    now = datetime.now().time()

    for start_time, end_time in night_modes:
        # Überspringe ungültige Zeiteinträge
        if start_time is None or end_time is None:
            continue

        if start_time < end_time:
            if start_time <= now < end_time:
                return True
        else:  # Zeitfenster über Mitternacht
            if now >= start_time or now < end_time:
                return True
    return False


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
    print(WEBAPP_URL + "hello")
    return {"message": "root" + WEBAPP_URL}


@app.get("/reload/{playlist_id}")
def reload(playlist_id: int):
    print(f"Starting to reload playlist {playlist_id} ....")
    response = requests.post(f"{PLAYBACK_SERVICE_URL}/reload/{playlist_id}")
    if response.status_code != 200:
        raise HTTPException(status_code=400, detail="Failed to reload playlist")
    print(f"Playlist {playlist_id} reloaded successfully.")
    return {"message": f"Playlist {playlist_id} reloaded successfully."}

@app.get("/play/{playlist_id}")
def play(playlist_id: int):
    """
    Send a request to the playback service to start playing music for a specific playlist.
    """
    print(f"Starting to play playlist {playlist_id} ....")
    response = requests.post(f"{PLAYBACK_SERVICE_URL}/play/{playlist_id}")
    if response.status_code != 200:
        raise HTTPException(status_code=400, detail="Failed to start playback")
    return {"message": f"Playback started for playlist {playlist_id}."}


@app.post("/play_in_cluster")
def play_in_cluster():
    """
    Send a request to the playback service to start playing music in cluster mode.
    """
    print("Starting to play in cluster ....")

    try:
        # Playlist-ID abrufen
        playlist_response = requests.get(f"{LOCALHOST_URL}/current-playlist-id", timeout=5)
        playlist_response.raise_for_status()
        playlist_id = playlist_response.json()

        if not isinstance(playlist_id, int):
            playlist_id = 0
            print("Unerwartete Antwort: Playlist-ID ist Null (Fallback Default-Playlist)")

        # Token holen und API-Call machen
        token = token_manager.get_token()
        if not token:
            raise HTTPException(status_code=401, detail="Token konnte nicht abgerufen werden")

        response = requests.post(
            f"{WEBAPP_URL}/api/playback/start/{playlist_id}/cluster/{RASPI_ID}",
            headers={
                'Content-Type': 'application/json',
                'Authorization': f'Bearer {token}'
            },
            timeout=5
        )

        if response.status_code != 200:
            raise HTTPException(status_code=response.status_code, detail="Fehlerhafte API-Antwort")

        return {"status": "ok", "playlist_id": playlist_id}

    except Exception as e:
        print(f"Fehler beim Starten von Cluster-Playback: {e}")
        raise HTTPException(status_code=500, detail="Interner Fehler beim Starten des Cluster-Modus")

@app.post("/skip_in_cluster")
def skip_in_cluster():
    """
    Send a request to the playback service to skip playing music in cluster mode.
    """
    print("skip in cluster ....")

    try:
        # Verbindung zur Datenbank aufbauen
        conn = get_db_connection()
        cur = conn.cursor()

        cur.execute("SELECT id FROM clusters LIMIT 1;")
        row = cur.fetchone()
        cluster_id = row[0] if row else None

        cur.close()
        conn.close()

        if cluster_id is None:
            raise Exception("Kein Cluster gefunden.")

        # Token holen und API-Call machen
        token = token_manager.get_token()
        if not token:
            raise HTTPException(status_code=401, detail="Token konnte nicht abgerufen werden")

        response = requests.post(
            f"{WEBAPP_URL}/api/playback/skip/cluster/{cluster_id}", 
            headers={
                'Content-Type': 'application/json',
                'Authorization': f'Bearer {token}'
            },
            timeout=5
        )

        if response.status_code != 200:
            raise HTTPException(status_code=response.status_code, detail="Fehlerhafte API-Antwort")

        return {"status": "ok"}

    except Exception as e:
        print(f"Fehler beim Skippen von Cluster-Playback: {e}")
        raise HTTPException(status_code=500, detail="Interner Fehler beim Skippen des Cluster-Modus")


@app.post("/stop")
def stop():
    response = requests.get(f"{PLAYBACK_SERVICE_URL}/stop")
    if response.status_code == 200:
        return {"message": "Playback stopped"}
    return JSONResponse(status_code=400, content={"message": "Failed to stop playback"})

@app.post("/skip")
def next_track():
    """
    Send a request to skip to the next track.
    """
    response = requests.get(f"{PLAYBACK_SERVICE_URL}/next")
    if response.status_code != 200:
        raise HTTPException(status_code=400, detail="Failed to skip to next track")
    return {"message": "Next track"}

# -------------------------------
# Night Mode and Eco Mode Management into the database
# -------------------------------

@app.put("/status-nightmode")
async def update_status_nightmode(request: Request):
    try:
        # Empfange die Daten aus dem Request-Body
        data = await request.json()
        if "room_id" not in data or "status" not in data:
            raise HTTPException(status_code=400, detail="room_id und status müssen angegeben werden")
        room_id = data.get("room_id")
        status = data.get("status")

        # Validierung
        if room_id is None or status is None:
            raise HTTPException(status_code=400, detail="room_id und status müssen angegeben werden")

        # Verbindung zur Datenbank aufbauen
        conn = get_db_connection()
        cur = conn.cursor()

        # Überprüfen, ob bereits ein Eintrag für die gegebene room_id existiert
        cur.execute("SELECT id FROM nightmodes WHERE room_id = %s;", (room_id,))
        existing_entry = cur.fetchone()

        if existing_entry:
            # Eintrag existiert, also Update des Status
            cur.execute(
                "UPDATE nightmodes SET status = %s WHERE room_id = %s;",
                (status, room_id)
            )
            conn.commit()
            message = f"Status für room_id {room_id} wurde erfolgreich aktualisiert"
        else:
            # Kein Eintrag vorhanden, also Insert eines neuen Eintrags
            cur.execute(
                "INSERT INTO nightmodes (start_time, end_time, status, room_id) VALUES (NULL, NULL, %s, %s);",
                (status, room_id)
            )
            conn.commit()
            message = f"Neuer NightMode-Eintrag für room_id {room_id} wurde erfolgreich hinzugefügt"

        # Ressourcen freigeben
        cur.close()
        conn.close()

        return {
            "message": message,
            "room_id": room_id,
            "new_status": status
        }
    except HTTPException as e:
        raise e
    except Exception as e:
        print("Fehler beim Aktualisieren des NightMode-Status:", e)
    raise HTTPException(status_code=500, detail="Fehler beim Aktualisieren")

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

    except HTTPException as e:
        raise e
    except Exception as e:
        print("Fehler beim Aktualisieren der Zeiten:", e)
        raise HTTPException(status_code=500, detail="Fehler beim Aktualisieren der Zeiten")


@app.put("/status-ecomode-only-status")
async def update_status_ecomode_only_status(request: Request):
    try:
        data = await request.json()
        status = data.get("status")

        if status is None:
            raise HTTPException(status_code=400, detail="Status muss angegeben werden")

        conn = get_db_connection()
        cur = conn.cursor()

        cur.execute("SELECT EXISTS (SELECT 1 FROM ecomodes);")
        has_entry = cur.fetchone()[0]

        if has_entry:
            cur.execute(
                "UPDATE ecomodes SET status = %s;",
                (status,)
            )
            conn.commit()
            message = f"EcoMode-Status wurde erfolgreich aktualisiert"
        else:
            cur.execute(
                "INSERT INTO ecomodes (status) VALUES (%s);",
                (status,)
            )
            conn.commit()
            message = f"Neuer EcoMode-Eintrag wurde erfolgreich hinzugefügt"

        cur.close()
        conn.close()

        return {
            "message": message,
            "new_status": status
        }

    except HTTPException as e:
        raise e
    except Exception as e:
        print("Fehler beim Aktualisieren des EcoMode-Status:", e)
        raise HTTPException(status_code=500, detail="Fehler beim Aktualisieren")


# Joshua
@app.put("/status-ecomode")
async def update_status_ecomode(request: Request):
    try:
        data = await request.json()
        status = data.get("status")

        if status is None:
            raise HTTPException(status_code=400, detail="Status muss angegeben werden")

        conn = get_db_connection()
        cur = conn.cursor()

        # Überprüfen, ob bereits ein Eintrag für den EcoMode existiert
        cur.execute("SELECT EXISTS (SELECT 1 FROM ecomodes);")
        has_entry = cur.fetchone()[0]

        if has_entry:
            # Update des Status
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
        required_fields = ["room_id", "start_time", "end_time", "playlist_id"]
        if not all(field in data for field in required_fields):
            raise HTTPException(status_code=400,
                                detail="room_id, start_time, end_time und playlist_id müssen angegeben werden")

        room_id = data.get("room_id")
        start_time = data.get("start_time")
        end_time = data.get("end_time")
        playlist_id = data.get("playlist_id")

        if room_id is None:
            raise HTTPException(status_code=400,
                                detail="room_id, start_time, end_time und playlist_id müssen angegeben werden")

        conn = get_db_connection()
        cur = conn.cursor()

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

    except HTTPException as e:
        raise e
    except Exception as e:
        print("Fehler beim Aktualisieren der Zeiten:", e)
        raise HTTPException(status_code=500, detail="Fehler beim Aktualisieren der Zeiten")

# -------------------------------
# Playlist Management 
# -------------------------------
@app.get("/current-playlist-id")
def get_current_playlist_id():
    """
    Holt die aktuelle Playlist-ID vom Playback Service.
    Falls keine gültige ID geliefert wird, bleibt der letzte bekannte Wert erhalten.
    """
    global current_playlist_id_cache

    try:
        response = requests.get(f"{PLAYBACK_SERVICE_URL}/current-playlist-id", timeout=5)
        response.raise_for_status()
        data = response.json()

        new_playlist_id = data.get("current_playlist_id")

        if isinstance(new_playlist_id, int):
            current_playlist_id_cache = new_playlist_id
        else:
            print("Antwort enthält keine gültige Playlist-ID. Behalte bisherigen Wert bei.")

    except requests.RequestException as e:
        print(f"Fehler beim Abrufen der aktuellen Playlist-ID: {e}")

    return JSONResponse(content={"playlist_id": current_playlist_id_cache})
    
@app.get("/current-song-name")
def get_current_song_name():
    """
    Holt den aktuellen Songtitel vom Playback-Service.
    """
    try:
        response = requests.get(f"{PLAYBACK_SERVICE_URL}/current-song", timeout=5)
        response.raise_for_status()
        data = response.json()

        song_name = data.get("current_song_name")

        if song_name:
            print(f"Aktueller Songtitel: {song_name}")
        else:
            print("Antwort enthält keinen gültigen Songnamen.")

        return JSONResponse(content={"current_song_name": song_name})

    except requests.RequestException as e:
        print(f"Fehler beim Abrufen des aktuellen Songtitels: {e}")
        return JSONResponse(
            status_code=500,
            content={"error": "Fehler beim Abrufen des aktuellen Songtitels"}
        )

@app.get("/current-song")
def get_current_song_id():
    """
    Holt den aktuellen Songtitel vom Playback-Service.
    """
    try:
        response = requests.get(f"{PLAYBACK_SERVICE_URL}/current-song-id", timeout=5)
        response.raise_for_status()
        data = response.json()

        song_id = data.get("current_song_id")

        if song_id:
            print(f"Aktueller Songtitel: {song_id}")
        else:
            print("Antwort enthält keinen gültigen Songnamen.")

        return JSONResponse(content={"current_song_id": song_id})

    except requests.RequestException as e:
        print(f"Fehler beim Abrufen des aktuellen Songtitels: {e}")
        return JSONResponse(
            status_code=500,
            content={"error": "Fehler beim Abrufen des aktuellen Songtitels"}
        )


# --------------------------------
# Playlist Management Helpers
# --------------------------------

def is_playlist_playing(playlist_id: int) -> bool:
    try:
        resp = requests.get(f"{PLAYBACK_SERVICE_URL}/current-playlist-id")
        if resp.status_code == 200:
            current_id = resp.json().get("current_playlist_id")
            return current_id == playlist_id
    except Exception as e:
        print(f"Error checking current playlist: {e}")
    return False


def get_playlist_info(playlist_id: int, cur) -> tuple[bool, bool]:
    cur.execute('SELECT id, "default" FROM playlists WHERE id = %s;', (playlist_id,))
    row = cur.fetchone()
    return (row is not None, row[1] if row else False)


def handle_playlist_not_in_db(playlist_id: int, cur) -> dict:
    print(f"Playlist {playlist_id} not found in DB, fetching and saving it ....")
    stop()

    print("Deleting all playlists except the default ....")
    cur.execute('SELECT id FROM playlists WHERE "default" IS NOT TRUE;')
    for pid, in cur.fetchall():
        print(f"Deleting playlist {pid} ....")
        delete_playlist(pid)

    print(f"Fetching and saving playlist {playlist_id} ....")
    if fetch_and_save_playlist(playlist_id):
        print(f"Playlist {playlist_id} fetched and saved successfully.")
        play(playlist_id)
        return {"message": f"Playlist {playlist_id} fetched, saved, and started."}
    else:
        raise HTTPException(status_code=500, detail="Failed to fetch and save playlist")


def compare_and_reload_if_same(playlist_id: int, cur) -> dict:
    # Toggle night mode on webapp
    token = token_manager.get_token()
    HEADERS = {
        'Content-Type': 'application/json',
        'Authorization': f'Bearer {token}'
    }
    try:
        response = requests.get(f"{WEBAPP_URL}/api/playlists/{playlist_id}", headers=HEADERS)
        data = response.json()
        compare_songs(data, playlist_id, cur)
        reload(playlist_id)
        return {"message": f"Playlist {playlist_id} is already playing."}
    except Exception as e:
        print(f"Error during playlist sync: {e}")
        return {"message": f"Playlist {playlist_id} is already playing, but sync failed."}


def start_playlist_from_db(playlist_id: int, cur) -> dict:
    # Toggle night mode on webapp
    print(f"Starting playlist {playlist_id} from DB ....")
    token = token_manager.get_token()
    HEADERS = {
        'Content-Type': 'application/json',
        'Authorization': f'Bearer {token}'
    }
    try:
        response = requests.get(f"{WEBAPP_URL}/api/playlists/{playlist_id}", headers=HEADERS)
        data = response.json()
        compare_songs(data, playlist_id, cur)
    except Exception as e:
        print(f"Error during playlist sync: {e}")
    stop()
    play(playlist_id)
    return {"message": f"Playback started for playlist {playlist_id}."}


@app.post("/playlist/{playlist_id}/start")
def start_playlist(playlist_id: int):
    """
    Starts playback of the specified playlist.

    This endpoint handles the logic for starting a playlist based on its existence
    in the database and whether it is currently playing. Depending on the state,
    it may handle missing playlists, reload the currently playing playlist,
    or start a new playlist from the database.

    Args:
        playlist_id (int): The ID of the playlist to start.

    Returns:
        dict: A response message or the result of the corresponding handler function based on the playlist state.
    """
    try:
        conn = get_db_connection()
        cur = conn.cursor()

        if is_currently_in_night_mode(cur):
            print(f"Playlist {playlist_id} skipped due to night mode.")
            return {"status": "err nightmode", "reason": "currently in night mode"}

        if playlist_id == 0:
            print("Playlist ID is 0, starting default playback ....")
            play(0)

        playlist_exists, is_default = get_playlist_info(playlist_id, cur)
        currently_playing = is_playlist_playing(playlist_id)

        if not playlist_exists and not currently_playing:
            return handle_playlist_not_in_db(playlist_id, cur)
        elif playlist_exists and currently_playing:
            return compare_and_reload_if_same(playlist_id, cur)
        elif playlist_exists and not currently_playing:
            return start_playlist_from_db(playlist_id, cur)
        else:
            return {"message": "Unhandled state."}

    finally:
        if cur:
            cur.close()
        if conn:
            conn.close()


@app.delete("/playlist/{playlist_id}/delete")
def \
        delete_playlist(playlist_id: int):
    """
    Deletes a playlist and removes all songs that are not associated with any other playlist.
    Also deletes the MP3 files of orphaned songs from the file system.
    Prevents deletion if the playlist is used in any TimedPlayback.
    """
    print(f"Deleting playlist {playlist_id} ....")
    conn = cur = None
    try:
        conn = get_db_connection()
        cur = conn.cursor()

        # Prevent deletion of default playlists
        if is_default_playlist(cur, playlist_id):
            raise HTTPException(status_code=400, detail="Default playlist cannot be deleted.")

        # Prevent deletion if used in timedplaybacks
        cur.execute("SELECT 1 FROM timedplaybacks WHERE playlist_id = %s LIMIT 1;", (playlist_id,))
        if cur.fetchone():
            raise HTTPException(
                status_code=400,
                detail="Playlist cannot be deleted because it is used in a timed playback."
            )

        orphaned_songs = find_orphaned_songs(cur, playlist_id)
        remove_playlist_from_db(cur, playlist_id)
        conn.commit()

        delete_orphaned_files(orphaned_songs)

        if is_playlist_playing(playlist_id):
            print(f"Stopping playback for playlist {playlist_id} ....")
            stop_playlist(playlist_id)

        return {"message": f"Playlist {playlist_id} and orphaned songs deleted successfully"}

    except HTTPException:
        raise
    except Exception as e:
        print(f"Error deleting playlist {playlist_id}: {e}")
        raise HTTPException(status_code=500, detail="Failed to delete playlist")
    finally:
        if cur:
            cur.close()
        if conn:
            conn.close()

def is_default_playlist(cur, playlist_id: int) -> bool:
    """
    Checks if the playlist has the 'default' flag set to TRUE.
    """
    cur.execute('SELECT "default" FROM playlists WHERE id = %s;', (playlist_id,))
    row = cur.fetchone()
    return row is not None and row[0] is True


def find_orphaned_songs(cur, playlist_id: int) -> list[str]:
    """
    Returns file paths of orphaned songs from the given playlist that are not associated with any other playlist.
    """
    cur.execute("""
        SELECT s.file_path
        FROM songs s
        WHERE s.id IN (
            SELECT song_id FROM playlist_song_association WHERE playlist_id = %s
        )
        AND s.id NOT IN (
            SELECT song_id FROM playlist_song_association WHERE playlist_id != %s
        );
    """, (playlist_id, playlist_id))

    return [row[0] for row in cur.fetchall()]


def remove_playlist_from_db(cur, playlist_id: int):
    """
    Removes playlist from associations and the playlists table.
    Also deletes orphaned songs from the database.
    """
    cur.execute("DELETE FROM playlist_song_association WHERE playlist_id = %s;", (playlist_id,))
    cur.execute("DELETE FROM playlists WHERE id = %s;", (playlist_id,))
    cur.execute("""
        DELETE FROM songs
        WHERE id NOT IN (
            SELECT DISTINCT song_id FROM playlist_song_association
        );
    """)


def delete_orphaned_files(file_paths: list[str]):
    """
    Deletes MP3 files from the file system for the given list of file paths.
    """
    for file_path in file_paths:
        if file_path and os.path.exists(file_path):
            try:
                os.remove(file_path)
                print(f"Deleted MP3 file: {file_path}")
            except Exception as e:
                print(f"Failed to delete MP3 file {file_path}: {e}")


@app.post("/playlist/{playlist_id}/addSong/{song_id}")
async def add_song_to_playlist(playlist_id: int, song_id: int, request: Request):
    """
    Adds a song to the specified playlist if it is not already associated.
    Expects full song metadata in JSON format in the request body.
    """
    print(f"Adding song {song_id} to playlist {playlist_id} ....")
    conn = cur = None
    try:
        # Get auth token
        token = token_manager.get_token()
        if not token:
            raise HTTPException(status_code=401, detail="Authentication token not available")

        headers = {
            "Authorization": f"Bearer {token}",
            "Content-Type": "application/json"
        }

        # Download MP3
        mp3_response = requests.get(f"{WEBAPP_URL}/api/songs/{song_id}", headers=headers)
        if mp3_response.status_code != 200:
            print(f"[!] Failed to download MP3 for song {song_id}: {mp3_response.status_code}")
            return None
        song_data = mp3_response.json()
        print(song_data)

        conn = get_db_connection()
        cur = conn.cursor()

        # Step 2: Check if song is already in playlist
        if is_song_in_playlist(cur, playlist_id, song_id):
            print(f"Song {song_id} is already in playlist {playlist_id}.")
            return {"message": "Song is already in the playlist."}
        conn.commit()
        # Step 3: Download and save the song using provided metadata
        print(f"Song {song_id} not in playlist {playlist_id}, downloading and saving ....")
        download_and_save_song(song_data, playlist_id)

        # Step 4: Reload playlist
        print(f"Reloading playlist {playlist_id} ....")
        reload(playlist_id)

        return {"message": "Song added to playlist successfully."}

    except Exception as e:
        print(f"Error adding song {song_id} to playlist {playlist_id}: {e}")
        raise HTTPException(status_code=500, detail="Internal server error")

    finally:
        if cur:
            cur.close()
        if conn:
            conn.close()


def is_song_in_playlist(cur, playlist_id: int, song_id: int) -> bool:
    """
    Checks whether the song is already associated with the given playlist.
    """
    cur.execute("""
        SELECT 1 FROM playlist_song_association
        WHERE playlist_id = %s AND song_id = %s
        LIMIT 1;
    """, (playlist_id, song_id))
    return cur.fetchone() is not None


@app.post("/playlist/{playlist_id}/deleteSong/{song_id}")
def delete_song_from_playlist(playlist_id: int, song_id: int):
    """
    Deletes a specific song from a playlist.
    If the song is not associated with any other playlist, it is also deleted from the songs table
    and its MP3 file is removed from the file system.
    - Receives: `playlist_id` (int) - The ID of the playlist.
                `song_id` (int) - The ID of the song to delete.
    - Returns: A JSON object indicating the result of the deletion.
    """
    print(f"Deleting song {song_id} from playlist {playlist_id} ....")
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
            # Fetch the file path before deleting the song
            cur.execute("SELECT file_path FROM songs WHERE id = %s;", (song_id,))
            file_path = cur.fetchone()

            # Delete the song from the songs table
            cur.execute("DELETE FROM songs WHERE id = %s;", (song_id,))

            # Delete the MP3 file from the file system
            if file_path and file_path[0] and os.path.exists(file_path[0]):
                try:
                    os.remove(file_path[0])
                    print(f"Deleted MP3 file: {file_path[0]}")
                except Exception as e:
                    print(f"Failed to delete MP3 file {file_path[0]}: {e}")

        conn.commit()
        cur.close()
        conn.close()
        reload(playlist_id)  # Reload the playlist after deletion
        return {"message": f"Song {song_id} deleted from playlist {playlist_id} successfully"}

    except Exception as e:
        print(f"Error deleting song {song_id} from playlist {playlist_id}: {e}")
        raise HTTPException(status_code=500, detail="Failed to delete song from playlist")


@app.get("/playlist/{playlist_id}/stop")
def stop_playlist(playlist_id: int):
    """
    Stop the playback of a specific playlist.
    """
    try:
        resp = requests.get(f"{PLAYBACK_SERVICE_URL}/current-playlist-id")
        if resp.status_code == 200:
            current_id = resp.json().get("current_playlist_id")
        else:
            current_id = None
    except Exception as e:
        print(f"Error checking current playlist: {e}")
        current_id = None

    if current_id != playlist_id:
        return {"message": f"Playlist {playlist_id} is not currently playing."}
    else:
        stop()
        return {"message": f"Playback stopped for playlist {playlist_id}."}


@app.put("/playlist/{playlist_id}/set-default")
def set_default_playlist(playlist_id: int):
    print(f"Setting playlist {playlist_id} as default ....")
    try:
        conn = get_db_connection()
        cur = conn.cursor()

        # Check if playlist exists
        cur.execute("SELECT id FROM playlists WHERE id = %s;", (playlist_id,))
        exists = cur.fetchone() is not None

        if not exists:
            print(f"playlist not found in db, fetching ...")
            # Fetch and save the playlist if it doesn't exist
            fetch_and_save_playlist(playlist_id)
            # After fetching, check again (should exist now)
            cur.execute("SELECT id FROM playlists WHERE id = %s;", (playlist_id,))
            if cur.fetchone() is None:
                raise HTTPException(status_code=500, detail="Playlist could not be fetched and saved.")

        # Set default = false for all playlists
        cur.execute("UPDATE playlists SET \"default\" = false;")
        # Set default = true for the selected playlist
        cur.execute("UPDATE playlists SET \"default\" = true WHERE id = %s;", (playlist_id,))
        conn.commit()
        print(f"Playlist {playlist_id} is now the default playlist.")
        return {"message": f"Playlist {playlist_id} is now the default playlist."}
    except Exception as e:
        print(f"Error setting default playlist: {e}")
        raise HTTPException(status_code=500, detail="Failed to set default playlist")
    finally:
        cur.close()
        conn.close()


# -------------------------------
# WebApp Connection Endpoints
# -------------------------------

# @app.get("/play-webapp")
# def play_webapp():
#     """
#     Send a request to the webapp to start playback.
#     Used to control the frontend application remotely.
#     """
#     print("send play ....")
#     response_webapp = requests.get(f"{WEBAPP_URL}/play")
#     if response_webapp.status_code == 200:
#         return {"message": "Play sent to webapp"}
#     return {"message": "Failed to send play to webapp"}, 400

# Endpoint to toggle night mode on Webapp
@app.get("/toggle-night-mode")
def toggle_night_mode(room_id: str):
    # Toggle night mode on local database (TODO: syncronisierung with webapp)
    try:
        conn = get_db_connection()
        cur = conn.cursor()

        # Aktuellen Status auslesen
        cur.execute("SELECT status FROM nightmodes WHERE room_id = %s;", (room_id,))
        row = cur.fetchone()

        if row is not None:
            current_status = row[0]
            # Status umdrehen (toggle)
            new_status = not current_status
            # Neuen Status speichern
            cur.execute("UPDATE nightmodes SET status = %s WHERE room_id = %s;", (new_status, room_id))
            conn.commit()
            print(f"Nightmode für room_id {room_id} erfolgreich auf {new_status} gesetzt.")
        else:
            print(f"Kein Eintrag für room_id {room_id} gefunden. Lokaler Toggle wird übersprungen.")

    except Exception as e:
        print(f"Fehler beim Toggeln von Nightmode: {e}")

    # Toggle night mode on webapp
    token = token_manager.get_token()

    if not token:
        raise HTTPException(status_code=401, detail="Token konnte nicht abgerufen werden")

    try:
        response = requests.patch(
            f"{WEBAPP_URL}/api/rooms/{room_id}/toggle-nightmode",
            headers={
                'Content-Type': 'application/json',
                'Authorization': f'Bearer {token}'
            },
            timeout=5
        )

        print(f"Nightmode-Toggle Response: {response.status_code}")
        print(response.text)

        if response.status_code == 401:
            # TODO: Trigger new token generation logic here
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

        # Stelle sicher, dass der Raum existiert
        cur.execute("SELECT id FROM rooms WHERE id = %s;", (room_id,))
        room_exists = cur.fetchone()

        if not room_exists:
            raise HTTPException(status_code=400, detail=f"Raum mit room_id {room_id} existiert nicht.")

        cur.execute("SELECT id FROM nightmodes WHERE room_id = %s;", (room_id,))
        existing = cur.fetchone()

        if existing:
            cur.execute(
                "UPDATE nightmodes SET start_time=%s, end_time=%s, status=%s WHERE room_id=%s;",
                (response_json["nightStartTime"], response_json["nightEndTime"], response_json["nightModeEnabled"],
                 room_id)
            )
            message = f"Status für room_id {room_id} wurde erfolgreich aktualisiert"
        else:
            cur.execute(
                "INSERT INTO nightmodes (start_time, end_time, status, room_id) VALUES (%s, %s, %s, %s);",
                (response_json["nightStartTime"], response_json["nightEndTime"], response_json["nightModeEnabled"],
                 room_id)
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
            cur.execute("SELECT status FROM nightmodes WHERE room_id = %s;", (room_id,))
            row = cur.fetchone()

            if row is not None:
                print("Status Nightmode aus der Datenbank geladen (Fallback).")
                return {"nightModeEnabled": row[0], "source": "database"}
            else:
                raise HTTPException(status_code=404, detail="Keine gültigen Daten gefunden")

        except Exception as db_error:
            print("Fehler beim Abrufen der Datenbankdaten:", db_error)
            raise HTTPException(status_code=500, detail="Interner Fehler (Fallback fehlgeschlagen)")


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

        # Stelle sicher, dass der Raum existiert
        cur.execute("SELECT id FROM rooms WHERE id = %s;", (room_id,))
        room_exists = cur.fetchone()

        if not room_exists:
            raise HTTPException(status_code=400, detail=f"Raum mit room_id {room_id} existiert nicht.")

        cur.execute("SELECT id FROM nightmodes WHERE room_id = %s;", (room_id,))
        existing = cur.fetchone()

        if existing:
            cur.execute(
                "UPDATE nightmodes SET start_time=%s, end_time=%s, status=%s WHERE room_id=%s;",
                (response_json["nightStartTime"], response_json["nightEndTime"], response_json["nightModeEnabled"],
                 room_id)
            )
        else:
            cur.execute(
                "INSERT INTO nightmodes (start_time, end_time, status, room_id) VALUES (%s, %s, %s, %s);",
                (response_json["nightStartTime"], response_json["nightEndTime"], response_json["nightModeEnabled"],
                 room_id)
            )

        conn.commit()
        cur.close()
        conn.close()

        return {
            "nightStartTime": response_json["nightStartTime"],
            "nightEndTime": response_json["nightEndTime"],
            "source": "external_api"
        }

    except Exception as e:
        print("Fehler beim Abrufen der Nightmode-Time-Info von der API:", e)

        # Fallback zur Datenbank
        try:
            conn = get_db_connection()
            cur = conn.cursor()
            cur.execute("SELECT start_time, end_time FROM nightmodes WHERE room_id = %s;", (room_id,))
            row = cur.fetchone()
            cur.close()
            conn.close()

            if row and row[0] is not None and row[1] is not None:
                return {
                    "nightStartTime": str(row[0]),
                    "nightEndTime": str(row[1]),
                    "source": "database"
                }
            else:
                # Wenn kein valider DB-Wert vorhanden ist
                return {
                    "nightStartTime": "Nothing",
                    "nightEndTime": "Nothing",
                    "source": "fallback"
                }

        except Exception as db_error:
            print("Fehler beim Abrufen der Datenbankdaten:", db_error)
            return {
                "nightStartTime": "Nothing",
                "nightEndTime": "Nothing",
                "source": "error"
            }


@app.get("/ecomode-info")
def fetch_ecomode_info():
    try:
        # Token holen und API-Call machen
        token = token_manager.get_token()
        if not token:
            raise HTTPException(status_code=401, detail="Token konnte nicht abgerufen werden")

        response = requests.get(
            f"{WEBAPP_URL}/api/clusters/1",  # TODO: dynamic implementieren
            headers={
                'Content-Type': 'application/json',
                'Authorization': f'Bearer {token}'
            },
            timeout=5
        )

        if response.status_code != 200:
            raise HTTPException(status_code=response.status_code, detail="Fehlerhafte API-Antwort")

        response_json = response.json()
        # Boolean-Wert aus "type" extrahieren
        eco_mode_enabled = response_json["type"] == "ClusterEcoDTO"

        # In die Datenbank speichern (insert oder update)
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute("SELECT 1 FROM ecomodes WHERE id=1;")
        existing = cur.fetchone()

        if existing:
            cur.execute(
                "UPDATE ecomodes SET status=%s WHERE id=1;",
                (eco_mode_enabled,)
            )
            message = f"ECO Status für cluster wurde erfolgreich aktualisiert"
        else:
            cur.execute("INSERT INTO ecomodes (id, status) VALUES (1, %s);", (eco_mode_enabled,))
            message = f"Neuer ECOMode-Eintrag für cluser wurde erfolgreich hinzugefügt"

        conn.commit()

        # Ressourcen freigeben
        cur.close()
        conn.close()

        return {"ecoModeEnabled": eco_mode_enabled, "source": "external_api"}

    except Exception as e:
        print("API-Fehler, versuche Datenbank:", e)

        # Fallback zur Datenbank
        try:
            conn = get_db_connection()
            cur = conn.cursor()
            cur.execute("SELECT status FROM ecomodes WHERE id = 1;")
            row = cur.fetchone()

            if row is not None:
                print("Status ECOmode aus der Datenbank geladen (Fallback).")
                return {"ecoModeEnabled": row[0], "source": "database"}
            else:
                raise HTTPException(status_code=404, detail="Keine gültigen Daten gefunden")

        except Exception as db_error:
            print("Fehler beim Abrufen der Datenbankdaten:", db_error)
            raise HTTPException(status_code=500, detail="Interner Fehler (Fallback fehlgeschlagen)")


@app.get("/default-mode-info")
def fetch_default_mode_info():
    # Datenbank
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute("SELECT status FROM ecomodes WHERE id = 1;")
        eco = cur.fetchone()
        if eco is not None:
            print("Status ECOmode aus der Datenbank geladen.")
            eco_status = eco[0]
        else:
            raise HTTPException(status_code=404, detail="Keine gültigen Daten gefunden (Ecomode)")

        cur.execute("SELECT status FROM nightmodes")
        night_statuses = cur.fetchall()
        if night_statuses:
            print("Status nightmodes aus der Datenbank geladen.")
            all_night_false = all(not row[0] for row in night_statuses)
        else:
            raise HTTPException(status_code=404, detail="Keine gültigen Daten gefunden (Nightmode)")

        # Nur wenn ALLE False sind, dann True zurückgeben
        if not eco_status and all_night_false:
            return {"defaultModeEnabled": True}
        else:
            return {"defaultModeEnabled": False}




    except Exception as db_error:
        print("Fehler beim Abrufen der Datenbankdaten:", db_error)
        raise HTTPException(status_code=500, detail="Interner Fehler")


@app.get("/next-timed-playback-info/{room_id}")
def fetch_next_timed_playback_info(room_id: str):
    try:
        conn = get_db_connection()
        cur = conn.cursor()

        # Stelle sicher, dass der Raum existiert
        cur.execute("SELECT id FROM rooms WHERE id = %s;", (room_id,))
        room_exists = cur.fetchone()

        if not room_exists:
            raise HTTPException(status_code=400, detail=f"Raum mit room_id {room_id} existiert nicht.")

        # Lade den nächsten geplanten Timed Playback-Eintrag
        cur.execute("""
            SELECT start_time 
            FROM timedplaybacks 
            WHERE room_id = %s 
            ORDER BY start_time ASC 
            LIMIT 1;
        """, (room_id,))
        row = cur.fetchone()

        cur.close()
        conn.close()

        if row:
            start_time = row[0]
            time_only = start_time.strftime("%H:%M:%S")
            return {"start_time": time_only, "source": "database"}
        else:
            # Kein Timed Playback vorhanden → gib "Nothing" zurück
            return {"start_time": "Nothing", "source": "database"}

    except Exception as e:
        print("Fehler beim Abrufen der Next Timed Playback Info:", e)
        raise HTTPException(status_code=500, detail="Interner Fehler")


@app.get("/current-playlist-name")
def fetch_current_playlist_name():
    try:
        response = requests.get(f"{LOCALHOST_URL}/current-playlist-id", timeout=5)
        response.raise_for_status()
        playlist_id = response.json()  # <- Direkt Integer oder None

        if playlist_id is None or not isinstance(playlist_id, int):
            print("Playlist-ID ist None oder kein Integer.")
            return {"name": "Nothing", "source": "fallback"}

        if playlist_id == 0:
            return {"name": "Default Playlist", "source": "default"}

    except requests.RequestException as e:
        print(f"Fehler beim Abrufen der aktuellen Playlist-ID: {e}")
        return {"name": "Nothing", "source": "error"}

    try:
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute("SELECT name FROM playlists WHERE id = %s;", (playlist_id,))
        row = cur.fetchone()
        cur.close()
        conn.close()

        if row:
            return {"name": row[0], "source": "database"}
        else:
            return {"name": None, "source": "not_found"}

    except Exception as e:
        print("Fehler beim Abrufen des Playlist-Namens:", e)
        raise HTTPException(status_code=500, detail="Interner Fehler beim Datenbankzugriff")


# -------------------------------
# Timed Playback Management
# -------------------------------

@app.post("/set-timed-playback")
async def set_timed_playback(request: Request):
    print("Setting timed playback ....")
    try:
        body = await request.json()
        room_id = body["room_id"]
        start_time = body["start_time"]
        end_time = body["end_time"]
        playlist_id = body["playlist_id"]
        tp_id = body["id"]

        conn = get_db_connection()
        cur = conn.cursor()
        if not ensure_playlist_exists(playlist_id, cur):
            fetch_and_save_playlist(playlist_id)

        cur.execute(
            "INSERT INTO timedplaybacks (id, room_id, start_time, end_time, playlist_id) VALUES (%s, %s, %s, %s, %s);",
            (tp_id, room_id, start_time, end_time, playlist_id)
        )
        conn.commit()
        print(f"Timed playback set for room {room_id} from {start_time} to {end_time} with playlist {playlist_id}")

        # Optional: schedule the playback
        requests.post(f"{SCHEDULE_URL}/{tp_id}")
        return {"message": "Timed playback scheduled successfully"}
    except Exception as e:
        print(f"Error scheduling timed playback: {e}")
        raise HTTPException(status_code=500, detail="Error scheduling timed playback")


def ensure_playlist_exists(playlist_id: int, cur) -> bool:
    """
    Checks if the playlist exists in the database.
    If not, tries to fetch and save it from the webapp.
    Returns True if the playlist exists (after fetch if needed), otherwise False.
    """
    cur.execute("SELECT id FROM playlists WHERE id = %s;", (playlist_id,))
    exists = cur.fetchone() is not None
    if not exists:
        print(f"Playlist {playlist_id} not found in DB, fetching ...")
        try:
            fetch_and_save_playlist(playlist_id)
            cur.execute("SELECT id FROM playlists WHERE id = %s;", (playlist_id,))
            exists = cur.fetchone() is not None
        except Exception as e:
            print(f"Failed to fetch and save playlist {playlist_id}: {e}")
            exists = False
    return exists


@app.delete("/delete-timed-playback/{timed_playback_id}")
def delete_timed_playback(timed_playback_id: int):
    print(f"Deleting timed playback with ID {timed_playback_id} ....")
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        requests.delete(f"{SCHEDULE_URL}/{timed_playback_id}")

        # Delete the timed playback from the database
        cur.execute("DELETE FROM timedplaybacks WHERE id = %s;", (timed_playback_id,))
        conn.commit()
        print(f"Timed playback with ID {timed_playback_id} deleted successfully.")
        return {"message": f"Timed playback with ID {timed_playback_id} deleted successfully"}
    except Exception as e:
        print(f"Error deleting timed playback with ID {timed_playback_id}: {e}")
        raise HTTPException(status_code=500, detail="Error deleting timed playback")


# ------------------------------
# Motion Detection
# -------------------------------

@app.get("/play_motion_detected")
def play_motion_detection():
    try:
        # Playlist-ID abrufen
        playlist_response = requests.get(f"{LOCALHOST_URL}/current-playlist-id", timeout=5)
        playlist_response.raise_for_status()
        playlist_id = playlist_response.json()

        if not isinstance(playlist_id, int):
            playlist_id = 0
            print("Unerwartete Antwort: Playlist-ID ist Null (Fallback Default-Playlist)")

        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute("SELECT status FROM ecomodes WHERE id = 1;")  # optional: filter by ID
        row = cur.fetchone()

        if row:
            print("Ecomode aus der Datenbank geladen.")
            if row[0] == True:
                response = requests.post(f"{LOCALHOST_URL}/playlist/{playlist_id}/start")
                if response.status_code == 200:
                    print("Playback started")
                else:
                    print("Failed to send play request for playlist")
        else:
            print("Keine Ecomode-Daten in der Datenbank gefunden. TODO: Implement API call")

        return None

    except Exception as e:
        print("Fehler beim Abrufen des Playlist-Play", e)
        raise HTTPException(status_code=500, detail="Interner Fehler")


@app.get("/timeout-duration")
def fetch_timeout_duration():
    try:
        # Verbindung zur Datenbank aufbauen
        conn = get_db_connection()
        cur = conn.cursor()

        cur.execute("SELECT id FROM clusters LIMIT 1;")
        row = cur.fetchone()
        cluster_id = row[0] if row else None

        cur.close()
        conn.close()

        if cluster_id is None:
            raise Exception("Kein Cluster gefunden.")

        # Token holen und API-Call machen
        token = token_manager.get_token()
        if not token:
            raise HTTPException(status_code=401, detail="Token konnte nicht abgerufen werden")

        response = requests.get(
            f"{WEBAPP_URL}/api/clusters/{cluster_id}",
            headers={
                'Content-Type': 'application/json',
                'Authorization': f'Bearer {token}'
            },
            timeout=5
        )

        if response.status_code != 200:
            raise HTTPException(status_code=response.status_code, detail="Fehlerhafte API-Antwort")

        response_json = response.json()

        # Timeout Duration aus modeConfig extrahieren
        timeout_duration = response_json.get("modeConfig", {}).get("timeout", 300)

        return {"timeoutDuration": timeout_duration, "source": "external_api"}

    except Exception as e:
        print("API-Fehler, verwende Standardwert:", e)

        # Fallback-Wert verwenden, wenn API-Fehler auftreten
        timeout_duration = 300  # Standard-Timeout Duration
        return {"timeoutDuration": timeout_duration, "source": "default"}


# -------------------------------
# TO  WebApp Sync Endpoint
# -------------------------------
def save_cluster_data_to_database(conn, data):
    """
    Saves cluster, playlist, room, EcoMode, NightMode, and TimedPlayback data to the database.
    Updates existing fields, adds new entries, and deletes outdated ones.
    """
    try:
        cur = conn.cursor()

        # --- Cluster Info ---
        if "clusterId" not in data:
            raise ValueError("Invalid data format. Missing 'clusterId'.")
        cluster_id = data["clusterId"]
        cluster_mode = data.get("clusterMode")
        cur.execute("""
             INSERT INTO clusters (id, mode)
             VALUES (%s, %s)
             ON CONFLICT (id) DO UPDATE SET mode = EXCLUDED.mode;
         """, (cluster_id, cluster_mode))
        conn.commit()
        print("Cluster data merged into the database.")

        # --- Rooms, EcoMode, NightMode, TimedPlaybacks ---
        room_ids_from_api = []
        for room_data in data.get("rooms", []):
            room_id = room_data["id"]
            room_ids_from_api.append(room_id)

            room_name = room_data.get("name", f"Room {room_id}")
            sensor_station_address = room_data.get("sensorStationMacAddress")

            cur.execute("""
                 INSERT INTO rooms (id, name, sensor_station_address, cluster_id)
                 VALUES (%s, %s, %s, %s)
                 ON CONFLICT (id) DO UPDATE
                     SET name = EXCLUDED.name,
                         cluster_id = EXCLUDED.cluster_id,
                         sensor_station_address = EXCLUDED.sensor_station_address;
             """, (room_id, room_name, sensor_station_address, cluster_id))

        if room_ids_from_api:
            # Räume, die gelöscht werden sollen (alle außer die aus der API)
            cur.execute("""
                SELECT id FROM rooms
                WHERE cluster_id = %s AND id NOT IN %s;
            """, (cluster_id, tuple(room_ids_from_api)))
            rooms_to_delete = [row[0] for row in cur.fetchall()]

            if rooms_to_delete:
                room_ids_tuple = tuple(rooms_to_delete)

                # Zuerst abhängige Daten löschen
                cur.execute("DELETE FROM nightmodes WHERE room_id IN %s;", (room_ids_tuple,))
                cur.execute("DELETE FROM ecomodes WHERE room_id IN %s;", (room_ids_tuple,))
                cur.execute("DELETE FROM timedplaybacks WHERE room_id IN %s;", (room_ids_tuple,))
                # Füge hier weitere abhängige Tabellen hinzu, falls vorhanden

                # Dann Räume löschen
                cur.execute("DELETE FROM rooms WHERE id IN %s;", (room_ids_tuple,))
        else:
            # Wenn keine Räume in der API übermittelt wurden → alles löschen für diesen Cluster
            cur.execute("DELETE FROM nightmodes WHERE room_id IN (SELECT id FROM rooms WHERE cluster_id = %s);", (cluster_id,))
            cur.execute("DELETE FROM ecomodes WHERE room_id IN (SELECT id FROM rooms WHERE cluster_id = %s);", (cluster_id,))
            cur.execute("DELETE FROM timedplaybacks WHERE room_id IN (SELECT id FROM rooms WHERE cluster_id = %s);", (cluster_id,))
            # Weitere Tabellen hier ergänzen

            cur.execute("DELETE FROM rooms WHERE cluster_id = %s;", (cluster_id,))


            mode_config = room_data.get("modeConfig", {})
            if mode_config:
                # --- EcoMode ---
                eco_status = mode_config.get("eco", False)
                cur.execute("""
                            INSERT INTO ecomodes (room_id, status)
                            VALUES (%s, %s) ON CONFLICT (room_id) DO
                            UPDATE SET status = EXCLUDED.status;
                            """, (room_id, eco_status))

                # --- NightMode ---
                night_status = mode_config.get("nightMode", False)
                night_start = mode_config.get("nightStartTime")
                night_end = mode_config.get("nightEndTime")
                cur.execute("""
                            INSERT INTO nightmodes (room_id, status, start_time, end_time)
                            VALUES (%s, %s, %s, %s) ON CONFLICT (room_id) DO
                            UPDATE
                                SET status = EXCLUDED.status,
                                start_time = EXCLUDED.start_time,
                                end_time = EXCLUDED.end_time;
                            """, (room_id, night_status, night_start, night_end))

                # TimedPlaybacks
                timed_playback_ids = []
                for tp in mode_config.get("assignedTimedPlaybacks", []):
                    print(f"Processing TimedPlayback: {tp}")
                    fetch_and_save_playlist(tp["playlistId"])  # Ensure the playlist exists
                    tp_id = tp["id"]
                    timed_playback_ids.append(tp_id)
                    start_time = datetime.combine(date.today(),
                                                  datetime.strptime(tp["startTime"], "%H:%M:%S").time()) if tp.get(
                        "startTime") else None
                    end_time = datetime.combine(date.today(),
                                                datetime.strptime(tp["endTime"], "%H:%M:%S").time()) if tp.get(
                        "endTime") else None

                    if start_time and end_time and end_time <= start_time:
                        end_time += timedelta(days=1)

                    cur.execute("""
                         INSERT INTO timedplaybacks (id, start_time, end_time, room_id, playlist_id)
                         VALUES (%s, %s, %s, %s, %s)
                         ON CONFLICT (id) DO UPDATE
                             SET start_time = EXCLUDED.start_time,
                                 end_time = EXCLUDED.end_time,
                                 room_id = EXCLUDED.room_id,
                                 playlist_id = EXCLUDED.playlist_id;
                     """, (
                        tp_id, start_time, end_time, room_id, tp["playlistId"]
                    ))
                    conn.commit()
                    # Call the scheduler API to schedule this playback
                    try:
                        response = requests.post(f"{SCHEDULE_URL}/{tp_id}")
                        print(f"Scheduler response for {tp_id}: {response.status_code} {response.text}")
                    except Exception as e:
                        print(f"Failed to schedule playback {tp_id}: {e}")

                # Remove old TimedPlaybacks not in the incoming data
                if timed_playback_ids:
                    cur.execute("""
                        SELECT id FROM timedplaybacks WHERE room_id = %s AND id NOT IN %s;
                    """, (room_id, tuple(timed_playback_ids)))
                else:
                    cur.execute("""
                        SELECT id FROM timedplaybacks WHERE room_id = %s;
                    """, (room_id,))
                old_timed_playbacks = [row[0] for row in cur.fetchall()]
                for old_tp_id in old_timed_playbacks:
                    try:
                        # Call the scheduler's DELETE endpoint
                        response = requests.delete(f"{SCHEDULE_URL}/{old_tp_id}")
                        if response.status_code == 200:
                            print(f"Deleted scheduled playback {old_tp_id} from scheduler.")
                        else:
                            print(
                                f"Failed to delete scheduled playback {old_tp_id}: {response.status_code} - {response.text}")
                    except Exception as e:
                        print(f"Error while deleting scheduled playback {old_tp_id}: {e}")
                cur.execute("DELETE FROM timedplaybacks WHERE id = ANY(%s);", (old_timed_playbacks,))

        conn.commit()
        print("Cluster data successfully saved to the database.")

    except Exception as e:
        conn.rollback()
        print(f"Error saving cluster data to the database: {e}")
        raise
    finally:
        cur.close()


def fetch_cluster_data_from_webapp():
    """
    Sends a sync request to the webapp and returns the parsed JSON.
    """
    print("Sending sync request to the webapp...")
    try:
        token = token_manager.get_token()
        if not token:
            raise Exception("Authentication token not available")

        headers = {
            "Authorization": f"Bearer {token}"
        }

        response = requests.get(
            f"{WEBAPP_URL}/api/raspberries/{RASPI_ID}/sync", headers=headers, timeout=5
        )

        print(f"Sync Response Status Code: {response.status_code}")
        print(f"Sync Response JSON: {response.json()}")

        if response.status_code == 200:
            return response.json()
        else:
            raise Exception(f"Failed sync: {response.status_code} - {response.text}")

    except requests.RequestException as e:
        print("Error while sending sync request:", e)
        raise Exception("Failed to connect to the webapp")


@app.api_route("/update-cluster", methods=["GET", "POST"])
def update_cluster():
    print("Updating cluster data from webapp...")
    conn = None
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        data = fetch_cluster_data_from_webapp()
        if data is None:
            raise HTTPException(status_code=500, detail="No data received from webapp")
        # If your webapp wraps the response:
        if "response" in data:
            data = data["response"]
        save_cluster_data_to_database(conn, data)
        print("Cluster data successfully updated.")

        try:
            response = requests.get(f"{BLE_MANAGER_URL}/update-device-configs")
            if response.status_code == 200:
                data = response.json()
                print(f"[+] Device configs updated successfully. {data['count']} entries loaded.")
                print(data["device_configs"])
            else:
                print(f"[!] Failed to update device configs: {response.status_code} - {response.text}")
        except requests.exceptions.RequestException as e:
            print(f"[!] Error while updating device configs: {e}")

        return {"message": "Cluster updated"}

    except Exception as e:
        print(f"Unexpected error during cluster update: {e}")
        raise HTTPException(status_code=500, detail="Internal server error")
    finally:
        if conn:
            conn.close()


@app.get("/sync")
def sync_route():
    try:
        data = fetch_cluster_data_from_webapp()
        return {"message": "Sync successful", "response": data}
    except Exception as e:

        raise HTTPException(status_code=500, detail=str(e))


@app.get("/fetch-playlist/{playlist_id}")
def fetch_and_save_playlist(playlist_id: int):
    """
    Fetches a playlist from the webserver and saves it to the database with its songs.
    Downloads MP3 files only if playlist is new.
    """
    print(f"Fetching playlist {playlist_id} from webserver...")

    try:
        token = token_manager.get_token()
        if not token:
            raise HTTPException(status_code=401, detail="Authentication token not available")

        headers = {
            "Authorization": f"Bearer {token}",
            "Content-Type": "application/json"
        }

        response = requests.get(f"{WEBAPP_URL}/api/playlists/{playlist_id}", headers=headers)
        if response.status_code != 200:
            raise HTTPException(status_code=response.status_code, detail="Failed to fetch playlist")

        playlist_data = response.json()
        print(f"Response Status Code: {response.status_code}")
        # print(f"Response JSON: {playlist_data}")

        conn = get_db_connection()
        cur = conn.cursor()

        cur.execute("SELECT id FROM playlists WHERE id = %s;", (playlist_id,))
        existing_playlist = cur.fetchone()

        if existing_playlist:
            print(f"[+] Playlist {playlist_id} already exists in the database.")
            compare_songs(playlist_data, playlist_id, cur)  # Only update differences
        else:
            print(f"[+] Playlist {playlist_id} not found. Inserting it into the database.")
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
            conn.commit()
            # Download and insert songs only if playlist is new
            for song in playlist_data.get("songs", []):
                download_and_save_song(song, playlist_id)

        conn.commit()
        print(f"[+] Playlist {playlist_id} and its songs saved to DB.")

        return {"message": f"Playlist {playlist_id} fetched and saved successfully"}

    except Exception as e:
        print(f"[!] Error fetching and saving playlist {playlist_id}: {e}")
        if 'conn' in locals():
            conn.rollback()
        raise HTTPException(status_code=500, detail="Internal server error")

    finally:
        if 'cur' in locals():
            cur.close()
        if 'conn' in locals():
            conn.close()


# Function to download the song and save it to the database

def download_and_save_song(song, playlist_id):
    """
    Downloads the MP3 for a song and saves the song metadata into the database.
    Manages its own database connection and cursor.
    """
    song_id = song["id"]
    title = song.get("title") or song.get("name")
    artist = song.get("artist", "Unknown Artist")
    duration = song.get("duration_seconds", 0)

    if not title:
        print(f"[!] Skipping song {song_id} (missing title)")
        return None

    conn = None
    try:
        # Get auth token
        token = token_manager.get_token()
        if not token:
            raise HTTPException(status_code=401, detail="Authentication token not available")

        headers = {
            "Authorization": f"Bearer {token}",
            "Content-Type": "application/json"
        }

        # Download MP3
        mp3_response = requests.get(f"{WEBAPP_URL}/api/songs/{song_id}/file", stream=True, headers=headers)
        if mp3_response.status_code != 200:
            print(f"[!] Failed to download MP3 for song {song_id}: {mp3_response.status_code}")
            return None

        os.makedirs(UPLOAD_FOLDER, exist_ok=True)
        file_location = os.path.join(UPLOAD_FOLDER, f"{song_id}.mp3")

        with open(file_location, "wb") as f:
            for chunk in mp3_response.iter_content(chunk_size=8192):
                if chunk:
                    f.write(chunk)

        print(f"[+] Downloaded MP3 for song {song_id} to {file_location}")

        # Open DB connection
        conn = get_db_connection()
        cur = conn.cursor()

        # Insert song metadata
        cur.execute(
            """
            INSERT INTO songs (id, title, artist, duration_seconds, file_path)
            VALUES (%s, %s, %s, %s, %s)
            ON CONFLICT (id) DO NOTHING;
            """,
            (song_id, title, artist, duration, file_location)
        )

        # Associate song with playlist
        cur.execute(
            """
            INSERT INTO playlist_song_association (playlist_id, song_id)
            VALUES (%s, %s)
            ON CONFLICT DO NOTHING;
            """,
            (playlist_id, song_id)
        )

        # Commit changes and cleanup
        conn.commit()
        cur.close()
        conn.close()

        return file_location

    except Exception as e:
        print(f"[!] Error processing song {song_id}: {e}")
        if conn:
            conn.rollback()
            conn.close()
        return None


def compare_songs(playlist_data, playlist_id, cur):
    """
    Compares songs in the incoming playlist with the ones already in the database.
    If a song does not exist or has changed, it will be updated or inserted.
    If a song doesn't exist, it will be downloaded and saved using the download_and_save_song function.
    """
    # Step 1: Fetch current songs in the playlist from the database
    cur.execute("""
        SELECT song_id, title, artist, duration_seconds FROM playlist_song_association
        JOIN songs ON playlist_song_association.song_id = songs.id
        WHERE playlist_id = %s;
    """, (playlist_id,))
    existing_songs = {row[0]: row[1:] for row in cur.fetchall()}  # Mapping song_id -> (title, artist, duration)

    # Step 2: Compare the incoming playlist's songs with the database
    for song in playlist_data.get("songs", []):
        song_id = song["id"]
        title = song.get("title") or song.get("name")
        artist = song.get("artist", "Unknown Artist")
        duration = song.get("duration_seconds", 0)

        # Skip song if title is missing
        if not title:
            print(f"[!] Skipping song {song_id} (missing title)")
            continue

        # Step 3: Check if the song exists in the database
        if song_id in existing_songs:
            # Song exists, check if any data has changed
            existing_title, existing_artist, existing_duration = existing_songs[song_id]
            if title != existing_title or artist != existing_artist or duration != existing_duration:
                print(f"[+] Song {song_id} data has changed. Updating...")
                # Update the song in the database
                cur.execute("""
                    UPDATE songs
                    SET title = %s, artist = %s, duration_seconds = %s
                    WHERE id = %s;
                """, (title, artist, duration, song_id))
            else:
                print(f"Song {song_id} is already up-to-date. No changes.")
        else:
            # Song doesn't exist, download and save it
            print(f"[+] Song {song_id} not found in database. Downloading and saving...")
            # Call the download_and_save_song function
            file_location = download_and_save_song(song, playlist_id)
            if file_location:
                print(f"[+] Song {song_id} downloaded and saved successfully.")
            else:
                print(f"[!] Failed to download song {song_id}.")

        # Step 4: Ensure the song is associated with the playlist
        cur.execute("""
            INSERT INTO playlist_song_association (playlist_id, song_id)
            VALUES (%s, %s)
            ON CONFLICT DO NOTHING;
        """, (playlist_id, song_id))


# ----------- Cluster Endpunkte -----------

@app.post("/clusters")
async def create_cluster(request: Request):
    data = await request.json()
    mode = data.get("mode")
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute("INSERT INTO clusters (mode) VALUES (%s) RETURNING id;", (mode,))
        cluster_id = cur.fetchone()[0]
        conn.commit()
        return {"id": cluster_id, "mode": mode}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
    finally:
        cur.close()
        conn.close()


@app.put("/clusters/{cluster_id}")
async def update_cluster(cluster_id: int, request: Request):
    data = await request.json()
    mode = data.get("mode")
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute("UPDATE clusters SET mode=%s WHERE id=%s;", (mode, cluster_id))
        conn.commit()
        return {"id": cluster_id, "mode": mode}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
    finally:
        cur.close()
        conn.close()


@app.delete("/clusters/{cluster_id}")
def delete_cluster(cluster_id: int):
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute("DELETE FROM clusters WHERE id=%s;", (cluster_id,))
        conn.commit()
        return {"message": f"Cluster {cluster_id} deleted"}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
    finally:
        cur.close()
        conn.close()


# ----------- Room Endpunkte -----------

@app.post("/rooms")
async def create_room(request: Request):
    data = await request.json()
    name = data.get("name")
    cluster_id = data.get("cluster_id")
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute("INSERT INTO rooms (name, cluster_id) VALUES (%s, %s) RETURNING id;", (name, cluster_id))
        room_id = cur.fetchone()[0]
        conn.commit()
        return {"id": room_id, "name": name, "cluster_id": cluster_id}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
    finally:
        cur.close()
        conn.close()


@app.put("/rooms/{room_id}")
async def update_room(room_id: int, request: Request):
    data = await request.json()
    name = data.get("name")
    cluster_id = data.get("cluster_id")
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute("UPDATE rooms SET name=%s, cluster_id=%s WHERE id=%s;", (name, cluster_id, room_id))
        conn.commit()
        return {"id": room_id, "name": name, "cluster_id": cluster_id}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
    finally:
        cur.close()
        conn.close()


@app.delete("/rooms/{room_id}")
def delete_room(room_id: int):
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute("DELETE FROM rooms WHERE id=%s;", (room_id,))
        conn.commit()
        return {"message": f"Room {room_id} deleted"}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
    finally:
        cur.close()
        conn.close()


# ----------- Speaker Endpunkte -----------

@app.post("/speakers")
async def create_speaker(request: Request):
    data = await request.json()
    name = data.get("name")
    room_id = data.get("room_id")
    bluetooth_mac_address = data.get("bluetooth_mac_address")
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute(
            "INSERT INTO speakers (name, room_id, bluetooth_mac_address) VALUES (%s, %s, %s) RETURNING id;",
            (name, room_id, bluetooth_mac_address)
        )
        speaker_id = cur.fetchone()[0]
        conn.commit()
        return {"id": speaker_id, "name": name, "room_id": room_id, "bluetooth_mac_address": bluetooth_mac_address}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
    finally:
        cur.close()
        conn.close()


@app.put("/speakers/{speaker_id}")
async def update_speaker(speaker_id: int, request: Request):
    data = await request.json()
    name = data.get("name")
    room_id = data.get("room_id")
    bluetooth_mac_address = data.get("bluetooth_mac_address")
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute(
            "UPDATE speakers SET name=%s, room_id=%s, bluetooth_mac_address=%s WHERE id=%s;",
            (name, room_id, bluetooth_mac_address, speaker_id)
        )
        conn.commit()
        return {"id": speaker_id, "name": name, "room_id": room_id, "bluetooth_mac_address": bluetooth_mac_address}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
    finally:
        cur.close()
        conn.close()


@app.delete("/speakers/{speaker_id}")
def delete_speaker(speaker_id: int):
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute("DELETE FROM speakers WHERE id=%s;", (speaker_id,))
        conn.commit()
        return {"message": f"Speaker {speaker_id} deleted"}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
    finally:
        cur.close()
        conn.close()


# ----------- SensorStation Endpunkte -----------

@app.post("/sensorstations")
async def create_sensorstation(request: Request):
    data = await request.json()
    sensor_type = data.get("sensor_type")
    status = data.get("status", False)
    room_id = data.get("room_id")
    speaker_id = data.get("speaker_id")
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute(
            "INSERT INTO sensor_stations (sensor_type, status, room_id, speaker_id) VALUES (%s, %s, %s, %s) RETURNING id;",
            (sensor_type, status, room_id, speaker_id)
        )
        sensor_id = cur.fetchone()[0]
        conn.commit()
        return {"id": sensor_id, "sensor_type": sensor_type, "status": status, "room_id": room_id,
                "speaker_id": speaker_id}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
    finally:
        cur.close()
        conn.close()


@app.put("/sensorstations/{sensor_id}")
async def update_sensorstation(sensor_id: int, request: Request):
    data = await request.json()
    sensor_type = data.get("sensor_type")
    status = data.get("status", False)
    room_id = data.get("room_id")
    speaker_id = data.get("speaker_id")
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute(
            "UPDATE sensor_stations SET sensor_type=%s, status=%s, room_id=%s, speaker_id=%s WHERE id=%s;",
            (sensor_type, status, room_id, speaker_id, sensor_id)
        )
        conn.commit()
        return {"id": sensor_id, "sensor_type": sensor_type, "status": status, "room_id": room_id,
                "speaker_id": speaker_id}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
    finally:
        cur.close()
        conn.close()


@app.delete("/sensorstations/{sensor_id}")
def delete_sensorstation(sensor_id: int):
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute("DELETE FROM sensor_stations WHERE id=%s;", (sensor_id,))
        conn.commit()
        return {"message": f"SensorStation {sensor_id} deleted"}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
    finally:
        cur.close()
        conn.close()
