import os
import asyncio
import requests
import psycopg2
from bleak import BleakClient
from flask import Flask, request, jsonify
import threading
import time

app = Flask(__name__)

DEVICE_ADDRESS = "5a:91:34:d8:9d:41"

MOTION_UUID = "87654321-4321-8765-4321-abcdef123456"
BUTTON_UUID = "43218765-8765-4321-8765-abcdef654321"
SONG_TITLE_UUID = "12345678-1234-5678-1234-56789abcdef0"
INFO_UUID = "abcdef01-2345-6789-abcd-ef0123456789"

PLAYBACK_SERVICE_URL = "http://music_player:5000/play"
STOP_SERVICE_URL = "http://music_player:5000/stop"
SKIP_SERVICE_URL = "http://music_player:5000/next"

API_MANAGER_URL = "http://groovetrail-api:8000"  

client = None
loop = asyncio.new_event_loop()
RECONNECT_DELAY = 5  # Sekunden zwischen Verbindungsversuchen

info_functions = []
info_index = 0  # wird beim Buttondruck erhöht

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

def send_night_mode(room_id):
    try:
        response = requests.get(f"{API_MANAGER_URL}/nightmode-status-info/{room_id}", timeout=5)
        
        if response.status_code == 200:
            data = response.json()
            print(f"NightMode Info: {data['nightModeEnabled']} (Quelle: {data['source']})")

            night_mode_enabled = "Nightmode: " + str(data.get("nightModeEnabled"))
            
            if night_mode_enabled:
                # Nur den Wert von "nightModeEnabled" extrahieren und senden
                future = asyncio.run_coroutine_threadsafe(send_iterating_info(night_mode_enabled), loop)
                print(f"nightModeEnabled: {night_mode_enabled}")
            else:
                print("Feld 'nightModeEnabled' nicht im Antwort-JSON gefunden.")

            return data
        
        else:
            print(f"Fehler beim Abrufen vom API Manager: {response.status_code}")
            return None

    except Exception as e:
        print(f"Fehler beim Request an API Manager: {e}")
        return None

def send_timed_nightmode(room_id):
    try:
        response = requests.get(f"{API_MANAGER_URL}/nightmode-time-info/{room_id}", timeout=5)

        if response.status_code == 200:
            data = response.json()
            print(f"Timed NightMode Info: {data['start_time']} (Quelle: {data['source']})")

            timed_info = "Timed-Ni:" + str(data.get("start_time"))

            if timed_info:
                # Nur den Wert von "start_time" extrahieren und senden
                future = asyncio.run_coroutine_threadsafe(send_iterating_info(timed_info), loop)
                print(f"start_time: {timed_info}")
            else:
                print("Feld 'start_time' nicht im Antwort-JSON gefunden.")

            return data

        else:
            print(f"Fehler beim Abrufen vom API Manager: {response.status_code}")
            return None

    except Exception as e:
        print(f"Fehler beim Request an API Manager: {e}")
        return None
    

def send_eco_mode(room_id):
    try:
        response = requests.get(f"{API_MANAGER_URL}/ecomode-info", timeout=5)

        if response.status_code == 200:
            data = response.json()
            print(f"EcoMode Info: {data['ecoModeEnabled']} (Quelle: {data['source']})")

            eco_mode_enabled = "EcoMode: " + str(data.get("ecoModeEnabled"))

            if eco_mode_enabled:
                # Nur den Wert von "ecoModeEnabled" extrahieren und senden
                future = asyncio.run_coroutine_threadsafe(send_iterating_info(eco_mode_enabled), loop)
                print(f"EcoMode: {eco_mode_enabled}")
            else:
                print("Feld 'ecoModeEnabled' nicht im Antwort-JSON gefunden.")

            return data

        else:
            print(f"Fehler beim Abrufen vom API Manager: {response.status_code}")
            return None

    except Exception as e:
        print(f"Fehler beim Request an API Manager: {e}")
        return None

def send_next_timed_playback(room_id):
    try:
        response = requests.get(f"{API_MANAGER_URL}/next-timed-playback-info/{room_id}", timeout=5)

        if response.status_code == 200:
            data = response.json()
            print(f"Next Timed Playback Info: {data['start_time']} (Quelle: {data['source']})")

            next_playback_info = "NextPlay:" + str(data.get("start_time"))

            if next_playback_info:
                # Nur den Wert von "start_time" extrahieren und senden
                future = asyncio.run_coroutine_threadsafe(send_iterating_info(next_playback_info), loop)
                print(f"start_time: {next_playback_info}")
            else:
                print("Feld 'start_time' nicht im Antwort-JSON gefunden.")  
            
            return data
        else:
            print(f"Fehler beim Abrufen vom API Manager: {response.status_code}")
            return None
    except Exception as e:
        print(f"Fehler beim Request an API Manager: {e}")
        return None

def send_current_playlist_name(room_id):
    try:
        response = requests.get(f"{API_MANAGER_URL}/current-playlist-name", timeout=5)

        if response.status_code == 200:
            data = response.json()
            print(f"Playlist: {data['name']} (Quelle: {data['source']})")

            playlist_name = "Playlist: " + str(data.get("name"))

            if playlist_name:
                # Nur den Wert von "name" extrahieren und senden
                future = asyncio.run_coroutine_threadsafe(send_iterating_info(playlist_name), loop)
                print(f"Playlist: {playlist_name}")
            else:
                print("Feld 'name' nicht im Antwort-JSON gefunden.")
            return data
        else:
            print(f"Fehler beim Abrufen vom API Manager: {response.status_code}")
            return None
    except Exception as e:
        print(f"Fehler beim Request an API Manager: {e}")
        return None

    # Dummy
    future = asyncio.run_coroutine_threadsafe(send_iterating_info("TODO: PlaylistName"), loop)
    print("[INFO] Name of Current Playlist (noch nicht implementiert)")

def send_default_mode(response_json):
    # Dummy
    future = asyncio.run_coroutine_threadsafe(send_iterating_info("TODO: DefaultMode"), loop)
    print("[INFO] DefaultMode-Funktion (noch nicht implementiert)")


def send_next_song(response_json):
    #Dummy
    future = asyncio.run_coroutine_threadsafe(send_iterating_info("TODO: NextSong"), loop)
    print("[INFO] Name of next Song in Playlist (noch nicht implementiert)")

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

info_functions = [
    send_night_mode,
    send_timed_nightmode,
    send_eco_mode,
    # send_default_mode,
    send_next_timed_playback,
    send_current_playlist_name,
    # send_next_song
    
]

async def button_handler(sender, data):
    global info_index
    button_state = int.from_bytes(data, byteorder="little")
    
    try:
        if button_state == 1:
            print("Play gedrückt!")
            requests.get(PLAYBACK_SERVICE_URL, timeout=2)
            requests.get(f"{API_MANAGER_URL}/play_webapp", timeout=2)
        elif button_state == 2:
            print("Stop gedrückt!")
            requests.get(STOP_SERVICE_URL, timeout=2)
        elif button_state == 3:
            print("Skip gedrückt!")
            requests.get(SKIP_SERVICE_URL, timeout=2)
        elif button_state == 4:
            print("Info gedrückt!")
            # Direkt hier iterieren und Info-Funktion ausführen
            if info_functions:
                current_func = info_functions[info_index % len(info_functions)]
                current_func(1) # TODO: room_id
                info_index += 1
            else:
                print("Keine Info-Funktionen definiert.")
        elif button_state == 5:
            print("Toggle Nightmode gedrückt!")
            requests.get(f"{API_MANAGER_URL}/toggle-night-mode?room_id={1}", timeout=2) #TODO: room_id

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