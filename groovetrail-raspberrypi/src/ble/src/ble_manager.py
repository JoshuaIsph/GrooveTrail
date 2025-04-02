import asyncio
import requests
from bleak import BleakClient

DEVICE_ADDRESS = "5a:91:34:d8:9d:41"  # Ersetze mit der MAC-Adresse des Arduino
MOTION_UUID = "87654321-4321-8765-4321-abcdef123456"  # UUID für Bewegung
BUTTON_UUID = "43218765-8765-4321-8765-abcdef654321"  # UUID für Buttons
SONG_TITLE_UUID = "12345678-1234-5678-1234-56789abcdef0"  # UUID für Song-Titel

PLAYBACK_SERVICE_URL = "http://music_player:5000/play"
STOP_SERVICE_URL = "http://music_player:5000/stop"
SKIP_SERVICE_URL = "http://music_player:5000/next"

def motion_handler(sender, data):
    motion_state = int.from_bytes(data, byteorder="little")
    print(f"Bewegung: {'Ja' if motion_state else 'Nein'}")

async def send_song_title(song_title, client):
    """
    Send the song title to the Arduino via BLE.
    """
    try:
        if client.is_connected:
            print(f"[+] Sending song title via BLE: {song_title}")
            await client.write_gatt_char(SONG_TITLE_UUID, song_title.encode("utf-8"))
            print("[+] Song title sent successfully.")
        else:
            print("[!] BLE device not connected.")
    except Exception as e:
        print(f"[!] Failed to send song title via BLE: {e}")

async def button_handler(sender, data, client):
    button_state = int.from_bytes(data, byteorder="little")
    
    if button_state == 1:
        print("Play gedrückt!")
        requests.get(PLAYBACK_SERVICE_URL)

        # Beispiel-Songtitel senden
        song_title = "Beispiel-Songtitel"
        await send_song_title(song_title, client)
        
    elif button_state == 2:
        print("Stop gedrückt!")
        requests.get(STOP_SERVICE_URL)
        
    elif button_state == 3:
        print("Skip gedrückt!")
        requests.get(SKIP_SERVICE_URL)
        
    elif button_state == 4:
        print("Platzhalter1 gedrückt!")  # Hier kann eine Funktion hinterlegt werden
        
    elif button_state == 5:
        print("Platzhalter2 gedrückt!")  # Hier kann eine Funktion hinterlegt werden

async def main():
    async with BleakClient(DEVICE_ADDRESS) as client:
        print(f"Verbunden mit {DEVICE_ADDRESS}")
        
        await client.start_notify(MOTION_UUID, motion_handler)
        await client.start_notify(BUTTON_UUID, lambda sender, data: asyncio.create_task(button_handler(sender, data, client)))

        try:
            while True:
                await asyncio.sleep(1)  # Hält die Verbindung offen
        except KeyboardInterrupt:
            print("Beende Verbindung...")
            await client.stop_notify(MOTION_UUID)
            await client.stop_notify(BUTTON_UUID)

asyncio.run(main())
