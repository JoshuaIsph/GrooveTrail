import os
import psycopg2
import requests
from fastapi import FastAPI
from typing import List
from fastapi import HTTPException, Request
from fastapi.responses import PlainTextResponse

from token_manager import TokenManager

import logging
import sys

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


app = FastAPI()

# Define the base URL of the playback service
PLAYBACK_SERVICE_URL = "http://music_player:5000"  # This is the name of the playback container

#Define the base URL of the webapp
WEBAPP_URL = "http://192.168.8.112:8080"

#Define path to the log file
LOG_FILE_PATH = "/var/log/groovetrail/groovetrail.log"

token_manager = TokenManager()
# Get the DATABASE_URL environment variable (set in Docker Compose)
DATABASE_URL = os.getenv("DATABASE_URL")

#2 Function to connect to PostgreSQL using DATABASE_URL
def get_db_connection():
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
    return {"message": "Failed to send play to music_player"}, 400

@app.get("/play-webapp")
def play_webapp():
    print("send play ....")
    # Send a request to the webapp to start playing
    response_webapp = requests.get(f"{WEBAPP_URL}/play") #TODO: right slug
    if response.status_code == 200:
        return {"message": "Play send to webapp"}
    return {"message": "Failed to send play to webapp"}, 400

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
            # TODO: Trigger new token generation logic here
            raise HTTPException(status_code=401, detail="Token ungültig oder abgelaufen")

        return {"status": "success", "response_code": response.status_code}

    except requests.exceptions.RequestException as e:
        print("Fehler bei Anfrage an Nightmode-Service:", e)
        raise HTTPException(status_code=500, detail="Interner Verbindungsfehler")

# Endpoints to fetch Data first from the DB and then from the Webapp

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


@app.get("/next-timed-playback-info/{room_id}")
def fetch_next_timed_playback_info(room_id: str):
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute("SELECT start_time FROM timedplaybacks WHERE room_id = %s;", (room_id,))
        row = cur.fetchone()

        if row:
            print("Next timed playback aus der Datenbank geladen.")
            start_time = row[0]
            return {"start_time": str(start_time), "source": "database"}
        else:
            print("TODO: Implement API call to fetch next timed playback info")
            #TODO
    except Exception as e:
        print("Fehler beim Abrufen der Next Timed Playback Info:", e)
        raise HTTPException(status_code=500, detail="Interner Fehler")

@app.get("/current-playlist-name")
def fetch_current_playlist_name():
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute("SELECT name FROM playlists;")
        row = cur.fetchone()

        if row:
            print("Aktuelle Playlist aus der Datenbank geladen.")
            return {"name": row[0], "source": "database"}

        else:
            print("TODO: Implement API call to fetch current playlist name")
            #TODO
    except Exception as e:
        print("Fehler beim Abrufen des Playlist-Namens:", e)
        raise HTTPException(status_code=500, detail="Interner Fehler")


# Endpoints to receive all Infos for the Display

@app.put("/status-nightmode")
async def update_status_nightmode(request: Request):
    try:
        # Empfange die Daten aus dem Request-Body
        data = await request.json()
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
                "UPDATE ecomodes SET status = %s;",
                (status,)
            )
            conn.commit()
            message = f"EcoMode-Status wurde erfolgreich aktualisiert"
        else:
            # Kein Eintrag vorhanden, also Insert eines neuen Eintrags
            cur.execute(
                "INSERT INTO ecomodes (status) VALUES (%s);",
                (status,)
            )
            conn.commit()
            message = f"Neuer EcoMode-Eintrag wurde erfolgreich hinzugefügt"

        # Ressourcen freigeben
        cur.close()
        conn.close()

        return {
            "message": message,
            "new_status": status
        }

    except Exception as e:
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
