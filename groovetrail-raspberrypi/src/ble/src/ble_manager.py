import os
import asyncio
import requests
import psycopg2
from bleak import BleakClient
from flask import Flask, request, jsonify
import threading
import time

from token_manager import TokenManager

app = Flask(__name__)

DEVICE_ADDRESS = "5a:91:34:d8:9d:41"
MOTION_UUID = "87654321-4321-8765-4321-abcdef123456"
BUTTON_UUID = "43218765-8765-4321-8765-abcdef654321"
SONG_TITLE_UUID = "12345678-1234-5678-1234-56789abcdef0"
INFO_UUID = "abcdef01-2345-6789-abcd-ef0123456789"

PLAYBACK_SERVICE_URL = "http://music_player:5000/play"
STOP_SERVICE_URL = "http://music_player:5000/stop"
SKIP_SERVICE_URL = "http://music_player:5000/next"

WEBAPP_IP = "192.168.8.112:8080"
NIGHTMODE_SERVICE_URL = "http://" + WEBAPP_IP + "/api/rooms/1/toggle-night-mode"
ITERATE_MODI_URL = "http://" + WEBAPP_IP + "/api/rooms/1"
API_MANAGER_URL = "http://groovetrail-api:8000"  # Name des Containers

# Get the DATABASE_URL environment variable (set in Docker Compose)
DATABASE_URL = os.getenv("DATABASE_URL")

client = None
loop = asyncio.new_event_loop()
RECONNECT_DELAY = 5  # Sekunden zwischen Verbindungsversuchen


info_functions = []
info_index = 0  # wird beim Buttondruck erhöht

token_manager = TokenManager()

#2 Function to connect to PostgreSQL using DATABASE_URL
def get_db_connection():
    conn = psycopg2.connect(DATABASE_URL)
    return conn

def send_night_mode(response_json):
    night_mode_enabled = "Nightmode: " + str(response_json.get("nightModeEnabled"))
    if night_mode_enabled is not None:
        # Nur den Wert von "nightModeEnabled" extrahieren und senden
        future = asyncio.run_coroutine_threadsafe(send_iterating_info(night_mode_enabled), loop)
        print(f"nightModeEnabled: {night_mode_enabled}")
    else:
        print("Feld 'nightModeEnabled' nicht im Antwort-JSON gefunden.")

def send_eco_mode(response_json):
    # Dummy
    future = asyncio.run_coroutine_threadsafe(send_iterating_info("TODO: EcoMode"), loop)
    print("[INFO] EcoMode-Funktion (noch nicht implementiert)")

def send_default_mode(response_json):
    # Dummy
    future = asyncio.run_coroutine_threadsafe(send_iterating_info("TODO: DefaultMode"), loop)
    print("[INFO] DefaultMode-Funktion (noch nicht implementiert)")


def send_wake_time(response_json):
    # Dummy
    future = asyncio.run_coroutine_threadsafe(send_iterating_info("TODO: WakeTime"), loop)
    print("[INFO] WakeTime-Funktion (noch nicht implementiert)")

def send_current_playlist_name(response_json):
    # Dummy
    future = asyncio.run_coroutine_threadsafe(send_iterating_info("TODO: PlaylistName"), loop)
    print("[INFO] Name of Current Playlist (noch nicht implementiert)")

def send_next_song(response_json):
    #Dummy
    future = asyncio.run_coroutine_threadsafe(send_iterating_info("TODO: NextSong"), loop)
    print("[INFO] Name of next Song in Playlist (noch nicht implementiert)")

def send_timed_nightmode(response_json):
    # Dummy
    future = asyncio.run_coroutine_threadsafe(send_iterating_info("TODO: TimedNightmode"), loop)
    print("[INFO] Timed Nightmode (noch nicht implementiert)")



info_functions = [
    send_night_mode,
    send_eco_mode,
    send_default_mode,
    send_wake_time,
    send_current_playlist_name,
    send_next_song,
    send_timed_nightmode
]

def motion_handler(sender, data):
    motion_state = int.from_bytes(data, byteorder="little")
    print(f"Bewegung: {'Ja' if motion_state else 'Nein'}")

async def send_song_title(song_title):
    global client
    try:
        if client and client.is_connected:
            print(f"[+] Sending song title via BLE: {song_title}")
            await client.write_gatt_char(SONG_TITLE_UUID, song_title.encode("utf-8"))
            print("[+] Song title sent successfully.")
            return {"status": "success", "message": "Song title sent"}
        else:
            print("[!] BLE device not connected.")
            return {"status": "error", "message": "BLE device not connected"}
    except Exception as e:
        print(f"[!] Failed to send song title via BLE: {e}")
        return {"status": "error", "message": str(e)}

async def send_iterating_info(info_message):
    global client
    try:
        if client and client.is_connected:
            print(f"[+] Sending iterating info via BLE: {info_message}")
            await client.write_gatt_char(INFO_UUID, info_message.encode("utf-8"))
            print("[+] Iterating info sent successfully.")
            return {"status": "success", "message": "Iterating info sent"}
        else:
            print("[!] BLE device not connected.")
            return {"status": "error", "message": "BLE device not connected"}
    except Exception as e:
        print(f"[!] Failed to send iterating info via BLE: {e}")
        return {"status": "error", "message": str(e)}

def button_info(room_id):
    try:
        conn = get_db_connection()
        cur = conn.cursor()

        # Versuche, den Eintrag aus der Datenbank zu holen
        cur.execute("SELECT status FROM nightmodes WHERE room_id = %s;", (room_id,))
        row = cur.fetchone()

        if row:
            print("Info aus der Datenbank geladen.")
            response_json = {"nightModeEnabled": row[0]}

        else:
            print("Keine Info in der Datenbank gefunden – API Call wird gemacht.")
            token = token_manager.get_token()
            if not token:
                print("Token konnte nicht abgerufen werden.")
                return

            response = requests.get(
                ITERATE_MODI_URL,
                headers={
                    'Content-Type': 'application/json',
                    'Authorization': f'Bearer {token}'
                },
                timeout=5
            )

            if response.status_code == 200:
                response_json = response.json()

                # In Datenbank speichern
                cur.execute(
                    "INSERT INTO infos (type, data) VALUES (%s, %s);", #TODO: not correct
                    ("modi", json.dumps(response_json))  # JSON als Text speichern
                )
                conn.commit()
            else:
                print(f"Fehlerhafte API-Antwort: {response.status_code}")
                return

        # Daten an Funktion übergeben
        global info_index
        if info_functions:
            func = info_functions[info_index % len(info_functions)]
            func(response_json)
            info_index += 1
        else:
            print("Keine Info-Funktionen definiert.")

    except Exception as e:
        print(f"Fehler in button_info: {e}")
    finally:
        cur.close()
        conn.close()


# def button_toggle_nigthmode():
#     token = token_manager.get_token()
#     if token:
#         response = requests.put(
#             NIGHTMODE_SERVICE_URL,
#             headers={
#                 'Content-Type': 'application/json',
#                 'Authorization': f'Bearer {token}'
#             },
#             timeout=5
#         )
#         print(f"Nightmode-Toggle Response: {response.status_code}")
#         print(response.text)
#     else:
#         print("Token nicht gefunden in Login-Antwort:", response_json)
# #         TODO: toggle new token generation, depending on the response code (all button actions)


async def button_handler(sender, data):
    button_state = int.from_bytes(data, byteorder="little")
    
    try:
        if button_state == 1:
            print("Play gedrückt!")
            requests.get(PLAYBACK_SERVICE_URL, timeout=2)
            requests.post(f"{API_MANAGER_URL}/play", timeout=2)
        elif button_state == 2:
            print("Stop gedrückt!")
            requests.get(STOP_SERVICE_URL, timeout=2)
        elif button_state == 3:
            print("Skip gedrückt!")
            requests.get(SKIP_SERVICE_URL, timeout=2)
        elif button_state == 4:
            print("Info gedrückt!")
            button_info(1) #only room_id 1 mockup
        elif button_state == 5:
            print("Toggle Nightmode gedrückt!")
            #button_toggle_nigthmode()
            requests.get(f"{API_MANAGER_URL}/toggle-night-mode", timeout=2)

    except requests.exceptions.RequestException as e:
        print(f"[!] Button action failed: {e}")


@app.route("/send_song_title", methods=["POST"])
def send_song_title_api():
    data = request.json
    song_title = data.get("song_title", "")
    if not song_title:
        return jsonify({"status": "error", "message": "No song title provided"}), 400
    
    future = asyncio.run_coroutine_threadsafe(send_song_title(song_title), loop)
    try:
        result = future.result(timeout=5)
        return jsonify(result)
    except Exception as e:
        return jsonify({"status": "error", "message": str(e)}), 500

async def ble_main():
    global client
    while True:  # Endlosschleife für automatische Wiederherstellung
        try:
            print("[BLE] Verbindungsaufbau wird versucht...")
            client = BleakClient(DEVICE_ADDRESS)
            await client.connect()
            print(f"Verbunden mit {DEVICE_ADDRESS}")
            
            await client.start_notify(MOTION_UUID, motion_handler)
            await client.start_notify(BUTTON_UUID, 
                lambda sender, data: asyncio.create_task(button_handler(sender, data)))
            
            # Warte solange verbunden
            while await client.is_connected():
                await asyncio.sleep(1)
                
        except Exception as e:
            print(f"Fehler in BLE-Verbindung: {e}")
        finally:
            # Aufräumen bei Abbruch
            if client and client.is_connected:
                print("Beende Verbindung...")
                try:
                    await client.stop_notify(MOTION_UUID)
                    await client.stop_notify(BUTTON_UUID)
                    await client.disconnect()
                except Exception as e:
                    print(f"Fehler beim Verbindungsabbau: {e}")
        
        print(f"Neuer Verbindungsversuch in {RECONNECT_DELAY} Sekunden...")
        await asyncio.sleep(RECONNECT_DELAY)

def run_ble():
    asyncio.set_event_loop(loop)
    loop.run_until_complete(ble_main())

def run_flask():
    app.run(host="0.0.0.0", port=8000)

if __name__ == "__main__":
    # BLE in einem separaten Thread starten
    ble_thread = threading.Thread(target=run_ble)
    ble_thread.daemon = True
    ble_thread.start()
    
    # Flask im Hauptthread starten
    run_flask()