import asyncio
import requests
from bleak import BleakClient

DEVICE_ADDRESS = "5a:91:34:d8:9d:41"  # Ersetze mit der MAC-Adresse des Arduino
MOTION_UUID = "87654321-4321-8765-4321-abcdef123456"  # UUID für Bewegung
BUTTON_UUID = "43218765-8765-4321-8765-abcdef654321"  # UUID für Buttons

PLAYBACK_SERVICE_URL = "http://music_player:5000/play"
STOP_SERVICE_URL = "http://music_player:5000/stop"
SKIP_SERVICE_URL = "http://music_player:5000/next"

def motion_handler(sender, data):
    motion_state = int.from_bytes(data, byteorder="little")
    print(f"Bewegung: {'Ja' if motion_state else 'Nein'}")

def button_handler(sender, data):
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
        print("Platzhalter1 gedrückt!")  # Hier kann eine Funktion hinterlegt werden
    elif button_state == 5:
        print("Platzhalter2 gedrückt!")  # Hier kann eine Funktion hinterlegt werden

async def main():
    async with BleakClient(DEVICE_ADDRESS) as client:
        print(f"Verbunden mit {DEVICE_ADDRESS}")
        
        await client.start_notify(MOTION_UUID, motion_handler)
        await client.start_notify(BUTTON_UUID, button_handler)

        try:
            while True:
                await asyncio.sleep(1)  # Hält die Verbindung offen
        except KeyboardInterrupt:
            print("Beende Verbindung...")
            await client.stop_notify(MOTION_UUID)
            await client.stop_notify(BUTTON_UUID)

asyncio.run(main())
