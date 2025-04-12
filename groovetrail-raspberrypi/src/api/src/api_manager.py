import os
import psycopg2
import requests
from fastapi import FastAPI
from typing import List
from fastapi import HTTPException, Request

from token_manager import TokenManager

app = FastAPI()
ROOM_ID = "1"

# Define the base URL of the playback service
PLAYBACK_SERVICE_URL = "http://music_player:5000"  # This is the name of the playback container

#Define the base URL of the ble service

#Define the base URL of the webapp
WEBAPP_URL = "http://192.168.8.112:8080"

token_manager = TokenManager()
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
def toggle_night_mode():
    token = token_manager.get_token()

    if not token:
        raise HTTPException(status_code=401, detail="Token konnte nicht abgerufen werden")

    try:
        response = requests.get(
            f"{WEBAPP_URL}/api/rooms/{ROOM_ID}/toggle-night-mode",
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
def fetch_nightmode_info(room_id: str):
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute("SELECT status FROM nightmodes WHERE room_id = %s;", (room_id,))
        row = cur.fetchone()

        if row:
            print("Status Nightmode aus der Datenbank geladen.")
            return {"nightModeEnabled": row[0], "source": "database"}

        else:
            # Token holen und API-Call machen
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

            # In die Datenbank speichern
            cur.execute(
                "INSERT INTO nightmodes (start_time, end_time, status, room_id) VALUES (NULL, NULL, %s, %s);",
                (response_json["nightModeEnabled"], room_id)
            )
            conn.commit()

            return {"nightModeEnabled": response_json["nightModeEnabled"], "source": "external_api"}

    except Exception as e:
        print("Fehler beim Abrufen der Nightmode-Info:", e)
        raise HTTPException(status_code=500, detail="Interner Fehler")


@app.get("/nightmode-time-info/{room_id}")
def fetch_nightmode_info(room_id: str):
    try:
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute("SELECT start_time, end_time FROM nightmodes WHERE room_id = %s;", (room_id,))
        row = cur.fetchone()

        if row:
            print("Timed Nightmode aus der Datenbank geladen.")
            start_time, end_time = row
            return {"start_time": str(start_time), "source": "database"}
        
        else:
            print("TODO: Implement db insert for timed nightmode")
            #TODO
    
    except Exception as e:
        print("Fehler beim Abrufen der Nightmode-Time-Info:", e)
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

        if room_id is None or start_time is None or end_time is None:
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