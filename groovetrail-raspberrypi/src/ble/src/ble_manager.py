import asyncio
import requests
from bleak import BleakClient
from flask import Flask, request, jsonify
import threading

app = Flask(__name__)

DEVICE_ADDRESS = "5a:91:34:d8:9d:41"
MOTION_UUID = "87654321-4321-8765-4321-abcdef123456"
BUTTON_UUID = "43218765-8765-4321-8765-abcdef654321"
SONG_TITLE_UUID = "12345678-1234-5678-1234-56789abcdef0"

PLAYBACK_SERVICE_URL = "http://music_player:5000/play"
STOP_SERVICE_URL = "http://music_player:5000/stop"
SKIP_SERVICE_URL = "http://music_player:5000/next"

client = None
loop = asyncio.new_event_loop()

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

async def button_handler(sender, data):
    button_state = int.from_bytes(data, byteorder="little")
    
    if button_state == 1:
        print("Play gedrückt!")
        requests.get(PLAYBACK_SERVICE_URL)
      
    elif button_state == 2:
        print("Stop gedrückt!")
        requests.get(STOP_SERVICE_URL)
        
    elif button_state == 3:
        print("Skip gedrückt!")
        requests.get(SKIP_SERVICE_URL)
        
    elif button_state == 4:
        print("Platzhalter1 gedrückt!")
        
    elif button_state == 5:
        print("Platzhalter2 gedrückt!")

@app.route("/send_song_title", methods=["POST"])
def send_song_title_api():
    data = request.json
    song_title = data.get("song_title", "")
    if not song_title:
        return jsonify({"status": "error", "message": "No song title provided"}), 400
    
    # Asynchronen Aufruf im richtigen Event Loop durchführen
    future = asyncio.run_coroutine_threadsafe(send_song_title(song_title), loop)
    result = future.result()
    return jsonify(result)

async def ble_main():
    global client
    client = BleakClient(DEVICE_ADDRESS)
    await client.connect()
    print(f"Verbunden mit {DEVICE_ADDRESS}")
    
    await client.start_notify(MOTION_UUID, motion_handler)
    await client.start_notify(BUTTON_UUID, lambda sender, data: asyncio.create_task(button_handler(sender, data)))
    
    try:
        while True:
            await asyncio.sleep(1)
    except Exception as e:
        print(f"Fehler in BLE-Verbindung: {e}")
    finally:
        print("Beende Verbindung...")
        await client.stop_notify(MOTION_UUID)
        await client.stop_notify(BUTTON_UUID)
        await client.disconnect()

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