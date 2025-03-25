import asyncio
import requests  # <--- Fehlender Import wurde hinzugefügt
from bleak import BleakClient

DEVICE_ADDRESS = "5a:91:34:d8:9d:41"  # Ersetze mit der MAC-Adresse des Arduino
MOTION_UUID = "87654321-4321-8765-4321-abcdef123456"  # UUID der Charakteristik
PLAYBACK_SERVICE_URL = "http://music_player:5000/play"  # Playback-Container-Adresse

def notification_handler(sender, data):
    motion_state = int.from_bytes(data, byteorder="little")  # Konvertiert die empfangenen Bytes in eine Zahl
    print(f"Bewegung: {'Ja' if motion_state else 'Nein'}")
    
    if motion_state:  # Wenn Bewegung erkannt wird
        try:
            response = requests.get(PLAYBACK_SERVICE_URL)
            print(f"Playback gestartet: {response.status_code}")
        except Exception as e:
            print(f"[!] Fehler beim Starten der Wiedergabe: {e}")

async def main():
    async with BleakClient(DEVICE_ADDRESS) as client:
        print(f"Verbunden mit {DEVICE_ADDRESS}")
        
        await client.start_notify(MOTION_UUID, notification_handler)
        
        try:
            while True:
                await asyncio.sleep(1)  # Hält die Verbindung offen
        except KeyboardInterrupt:
            print("Beende Verbindung...")
            await client.stop_notify(MOTION_UUID)

asyncio.run(main())
