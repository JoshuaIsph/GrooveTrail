import os
import asyncio
import requests
import psycopg2
from bleak import BleakClient
from flask import Flask, request, jsonify
import threading
import time
from asyncio import Lock

import logging
import sys

# Check if logging to file is enabled via environment variable
LOG_TO_FILE = os.getenv("LOG_TO_FILE", "1") == "1"  # Enabled by default

# Configure logging to file if LOG_TO_FILE is enabled
if LOG_TO_FILE:
    logging.basicConfig(
        filename="/var/log/groovetrail/groovetrail.log",  # Log file path
        level=logging.INFO,  # Log level
        format='[ble] %(asctime)s - %(levelname)s - %(message)s',  # Log message format
    )

    class PrintLogger:
        """
        Redirects stdout and stderr to the logger.
        """

        def __init__(self, logger):
            """
            Initialize the PrintLogger with a logger instance.

            Args:
                logger (logging.Logger): Logger instance to write messages to.
            """
            self.logger = logger

        def write(self, message):
            """
            Write a message to the logger if it is not empty.

            Args:
                message (str): The message to log.
            """
            if message.strip():
                self.logger.info(message.strip())

        def flush(self):
            """
            Flush method for compatibility with file-like interfaces.
            """
            pass

    # Redirect stdout and stderr to the logger
    sys.stdout = PrintLogger(logging.getLogger())
    sys.stderr = PrintLogger(logging.getLogger())

# Initialize the Flask application
app = Flask(__name__)

# URLs for playback and API services
PLAYBACK_SERVICE_URL = "http://music_player:5000/play"  # URL to start playback
STOP_SERVICE_URL = "http://music_player:5000/stop"  # URL to stop playback
SKIP_SERVICE_URL = "http://music_player:5000/next"  # URL to skip to the next track

API_MANAGER_URL = "http://groovetrail-api:8000"  # URL for the API manager

# Get the database connection URL from environment variables (injected by Docker Compose)
DATABASE_URL = os.getenv("DATABASE_URL")

# Dictionary to store BLE clients for each room
clients = {}

# Global dictionary to manage timers for each room_id
active_timers = {}

# Create a new asyncio event loop for BLE operations
loop = asyncio.new_event_loop()

# Delay in seconds before reconnecting to BLE devices
RECONNECT_DELAY = 5

# List of functions to send information via BLE
info_functions = []

# Index to track the current info function
info_index = 0

# Dictionary to store asyncio locks for BLE operations
ble_locks = {}

# -------------------------------
# Helper Functions
# -------------------------------
def get_db_connection():
    """
    Establishes and returns a new PostgreSQL database connection using the DATABASE_URL.

    Returns:
        psycopg2.extensions.connection: A connection object to interact with the PostgreSQL database.
    """
    conn = psycopg2.connect(DATABASE_URL)
    return conn

DEVICE_CONFIGS = []  # List to store BLE device configurations.
ble_tasks = {}  # Dictionary mapping room IDs to asyncio tasks for BLE connections.

def load_device_configs():
    """
    Loads BLE device configurations from the database and updates the global DEVICE_CONFIGS list.

    Queries the database for rooms with a sensor station address and formats the results
    into a list of dictionaries containing room IDs and BLE addresses.

    Raises:
        psycopg2.DatabaseError: If there is an issue with the database connection or query.
    """
    global DEVICE_CONFIGS

    conn = get_db_connection()
    cur = conn.cursor()

    # Query to fetch room IDs and sensor station addresses
    cur.execute("SELECT id, sensor_station_address FROM rooms WHERE sensor_station_address IS NOT NULL;")
    rows = cur.fetchall()

    cur.close()
    conn.close()

    # Format the results into a list of dictionaries
    DEVICE_CONFIGS = [
        {
            "room_id": str(row[0]).zfill(12),  # Zero-pads the room ID to 12 characters
            "address": row[1]  # BLE address of the sensor station
        }
        for row in rows
    ]

    print(f"Loaded {len(DEVICE_CONFIGS)} device configs.")

def update_ble_tasks():
    """
    Updates BLE tasks by starting new tasks for newly added rooms and stopping tasks for removed rooms.

    Compares the current BLE tasks with the updated device configurations to determine
    which tasks need to be started or stopped.

    Raises:
        asyncio.CancelledError: If a task is cancelled during the update process.
    """
    global ble_tasks, DEVICE_CONFIGS

    # Extract room IDs from the current and new configurations
    new_room_ids = {d['room_id'] for d in DEVICE_CONFIGS}
    current_room_ids = set(ble_tasks.keys())

    # Start tasks for new rooms
    rooms_to_start = new_room_ids - current_room_ids
    for room_id in rooms_to_start:
        address = next(d['address'] for d in DEVICE_CONFIGS if d['room_id'] == room_id)
        task = loop.create_task(ble_main_for_room(room_id, address))  # Create a new asyncio task
        ble_tasks[room_id] = task
        print(f"[BLE] Started BLE task for new room {room_id}")

    # Stop tasks for removed rooms
    rooms_to_stop = current_room_ids - new_room_ids
    for room_id in rooms_to_stop:
        task = ble_tasks.pop(room_id)
        task.cancel()  # Cancel the asyncio task
        print(f"[BLE] Stopped BLE task for removed room {room_id}")

@app.route("/update-device-configs", methods=["GET"])
def update_device_configs():
    """
    Flask route to update BLE device configurations and tasks.

    Calls `load_device_configs` to refresh the device configurations from the database
    and `update_ble_tasks` to synchronize the BLE tasks with the updated configurations.

    Returns:
        flask.Response: A JSON response containing the updated device configurations.
    """
    load_device_configs()
    update_ble_tasks()
    return jsonify({
        "message": "Device configs updated",
        "count": len(DEVICE_CONFIGS),
        "device_configs": DEVICE_CONFIGS
    })


def generate_uuids(room_id):
    """
    Generates a dictionary of BLE UUIDs for a given room ID.

    Args:
        room_id (str): The room ID to generate UUIDs for.

    Returns:
        dict: A dictionary containing UUIDs for motion, button, song title, and info.
    """
    return {
        "MOTION_UUID": f"87654321-4321-8765-4321-{room_id}",
        "BUTTON_UUID": f"43218765-8765-4321-8765-{room_id}",
        "SONG_TITLE_UUID": f"12345678-1234-5678-abcd-{room_id}",
        "INFO_UUID": f"abcdef01-2345-6789-abcd-{room_id}",
    }


async def stop_after_timeout(duration_sec, room_id):
    """
    Stops playback after a specified timeout duration if no motion is detected.

    Args:
        duration_sec (int): The timeout duration in seconds.
        room_id (str): The room ID for which playback should be stopped.
    """
    try:
        await asyncio.sleep(duration_sec)

        conn = get_db_connection()
        cur = conn.cursor()

        # Query the ecomodes table to check the status for the given room ID
        cur.execute("SELECT status FROM ecomodes WHERE room_id = %s", (room_id,))
        result = cur.fetchone()

        cur.close()
        conn.close()

        if result and result[0] is True:
            # Send a request to stop playback if the status is True
            requests.post(f"{API_MANAGER_URL}/stop", timeout=10)
            print(f"[{room_id}] Playback stopped after {duration_sec} seconds of inactivity.")
    except Exception as e:
        print(f"[{room_id}] Error stopping playback after timeout: {e}")
    finally:
        # Remove the timer from the active timers dictionary
        active_timers.pop(room_id, None)


async def send_iterating_info(info_message, room_id):
    """
    Sends an iterating info message via BLE to a specific room.

    Args:
        info_message (str): The info message to send.
        room_id (str): The room ID to send the message to.

    Returns:
        dict: A dictionary containing the status and message of the operation.
    """
    try:
        client = clients.get(room_id)
        uuids = generate_uuids(room_id)
        if room_id not in ble_locks:
            ble_locks[room_id] = Lock()

        if client and client.is_connected:
            async with ble_locks[room_id]:
                print(f"[+] Sending iterating info via BLE to {room_id}: {info_message}")
                await client.write_gatt_char(uuids["INFO_UUID"], info_message.encode("utf-8"))
                return {"status": "success", "message": "Iterating info sent"}
        else:
            print(f"[!] BLE device for {room_id} not connected.")
            return {"status": "error", "message": "BLE device not connected"}
    except Exception as e:
        print(f"[!] Failed to send iterating info via BLE: {e}")
        return {"status": "error", "message": str(e)}


def send_night_mode(room_id):
    """
    Sends the current night mode status to a specific room via BLE.

    Args:
        room_id (str): The room ID to send the night mode status to.

    Returns:
        dict or None: The response data from the API if successful, otherwise None.
    """
    try:
        response = requests.get(f"{API_MANAGER_URL}/nightmode-status-info/{room_id}", timeout=10)

        if response.status_code == 200:
            data = response.json()
            print(f"NightMode Info: {data['nightModeEnabled']} (Source: {data['source']})")

            night_mode_enabled = "Nightmode:" + str(data.get("nightModeEnabled"))

            if night_mode_enabled:
                # Send the night mode status via BLE
                future = asyncio.run_coroutine_threadsafe(send_iterating_info(night_mode_enabled, room_id), loop)
                print(f"nightModeEnabled: {night_mode_enabled}")
            else:
                print("Field 'nightModeEnabled' not found in the response JSON.")

            return data

        else:
            print(f"Error fetching from API Manager: {response.status_code}")
            return None

    except Exception as e:
        print(f"Error making request to API Manager: {e}")
        return None


def send_timed_nightmode(room_id):
    """
    Sends the timed night mode start time to a specific room via BLE.

    Args:
        room_id (str): The room ID to send the timed night mode start time to.

    Returns:
        dict or None: The response data from the API if successful, otherwise None.
    """
    try:
        response = requests.get(f"{API_MANAGER_URL}/nightmode-time-info/{room_id}", timeout=10)

        if response.status_code == 200:
            data = response.json()
            print(f"Timed NightMode Info: {data['nightStartTime']} (Source: {data['source']})")

            timed_info = "Timed-Ni:" + str(data.get("nightStartTime"))

            if timed_info:
                # Send the timed night mode start time via BLE
                future = asyncio.run_coroutine_threadsafe(send_iterating_info(timed_info, room_id), loop)
                print(f"start_time: {timed_info}")
            else:
                print("Field 'nightStartTime' not found in the response JSON.")

            return data

        else:
            print(f"Error fetching from API Manager: {response.status_code}")
            return None

    except Exception as e:
        print(f"Error making request to API Manager: {e}")
        return None

def send_eco_mode(room_id):
    """
    Sends the current eco mode status to a specific room via BLE.

    Args:
        room_id (str): The room ID to send the eco mode status to.

    Returns:
        dict or None: The response data from the API if successful, otherwise None.
    """
    try:
        response = requests.get(f"{API_MANAGER_URL}/ecomode-info", timeout=10)

        if response.status_code == 200:
            data = response.json()
            print(f"EcoMode Info: {data['ecoModeEnabled']} (Source: {data['source']})")

            eco_mode_enabled = "EcoMode: " + str(data.get("ecoModeEnabled"))

            if eco_mode_enabled:
                # Extract and send the value of "ecoModeEnabled"
                future = asyncio.run_coroutine_threadsafe(send_iterating_info(eco_mode_enabled, room_id), loop)
                print(f"EcoMode: {eco_mode_enabled}")
            else:
                print("Field 'ecoModeEnabled' not found in the response JSON.")

            return data

        else:
            print(f"Error fetching from API Manager: {response.status_code}")
            return None

    except Exception as e:
        print(f"Error making request to API Manager: {e}")
        return None

def send_next_timed_playback(room_id):
    """
    Sends the next timed playback start time to a specific room via BLE.

    Args:
        room_id (str): The room ID to send the next timed playback start time to.

    Returns:
        dict or None: The response data from the API if successful, otherwise None.
    """
    try:
        response = requests.get(f"{API_MANAGER_URL}/next-timed-playback-info/{room_id}", timeout=10)

        if response.status_code == 200:
            data = response.json()
            print(f"Next Timed Playback Info: {data['start_time']} (Source: {data['source']})")

            next_playback_info = "NextPlay:" + str(data.get("start_time"))

            if next_playback_info:
                # Extract and send the value of "start_time"
                future = asyncio.run_coroutine_threadsafe(send_iterating_info(next_playback_info, room_id), loop)
                print(f"start_time: {next_playback_info}")
            else:
                print("Field 'start_time' not found in the response JSON.")

            return data
        else:
            print(f"Error fetching from API Manager: {response.status_code}")
            return None
    except Exception as e:
        print(f"Error making request to API Manager: {e}")
        return None

def send_current_playlist_name(room_id):
    """
    Sends the current playlist name to a specific room via BLE.

    Args:
        room_id (str): The room ID to send the current playlist name to.

    Returns:
        dict or None: The response data from the API if successful, otherwise None.
    """
    try:
        response = requests.get(f"{API_MANAGER_URL}/current-playlist-name", timeout=10)

        if response.status_code == 200:
            data = response.json()
            print(f"Playlist: {data['name']} (Source: {data['source']})")

            playlist_name = "Playlist:" + str(data.get("name"))

            if playlist_name:
                # Extract and send the value of "name"
                future = asyncio.run_coroutine_threadsafe(send_iterating_info(playlist_name, room_id), loop)
                print(f"Playlist: {playlist_name}")
            else:
                print("Field 'name' not found in the response JSON.")
            return data
        else:
            print(f"Error fetching from API Manager: {response.status_code}")
            return None
    except Exception as e:
        print(f"Error making request to API Manager: {e}")
        return None

def send_default_mode(room_id):
    """
    Sends the default mode status to a specific room via BLE.

    Args:
        room_id (str): The room ID to send the default mode status to.

    Returns:
        dict or None: The response data from the API if successful, otherwise None.
    """
    try:
        response = requests.get(f"{API_MANAGER_URL}/default-mode-info", timeout=10)

        if response.status_code == 200:
            data = response.json()
            print(f"DefaultMode: {data['defaultModeEnabled']}")

            status = "Default: " + str(data.get("defaultModeEnabled"))

            if status:
                # Extract and send the value of "defaultModeEnabled"
                future = asyncio.run_coroutine_threadsafe(send_iterating_info(status, room_id), loop)
                print(f"DefaultMode: {status}")
            else:
                print("Field 'defaultModeEnabled' not found in the response JSON.")
            return data
        else:
            print(f"Error fetching from API Manager: {response.status_code}")
            return None
    except Exception as e:
        print(f"Error making request to API Manager: {e}")
        return None


def send_next_song(response_json):
    """
    Dummy function to send the name of the next song in the playlist via BLE.

    Args:
        response_json (dict): The response JSON containing song information (not used yet).
    """
    future = asyncio.run_coroutine_threadsafe(send_iterating_info("TODO: NextSong"), loop)
    print("[INFO] Name of next Song in Playlist (noch nicht implementiert)")


async def motion_handler(sender, data, room_id):
    """
    Handles motion sensor BLE notifications for a specific room.

    Args:
        sender: The BLE sender.
        data (bytes): The data received from the BLE device.
        room_id (str): The room ID associated with the BLE device.
    """
    motion_state = int.from_bytes(data, byteorder="little")
    print(f"[{room_id}] Bewegung: {'Ja' if motion_state else 'Nein'}")

    if motion_state == 1:
        # Wenn ein Timer läuft: abbrechen
        if room_id in active_timers:
            timer_task = active_timers.pop(room_id)
            timer_task.cancel()
            print(f"[{room_id}] Bewegung erkannt – Timer abgebrochen.")

        # Playback starten
        try:
            requests.get(f"{API_MANAGER_URL}/play_motion_detected", timeout=10)
        except Exception as e:
            print(f"[{room_id}] Fehler beim Senden der Bewegungsdaten: {e}")

    elif motion_state == 0:
        try:
            # Timeout-Dauer abrufen
            response = requests.get(f"{API_MANAGER_URL}/timeout-duration", timeout=10)
            if response.status_code == 200:
                duration_sec = response.json().get("timeoutDuration", 300)
                print(f"[{room_id}] Timer gestartet für {duration_sec} Sekunden.")
            else:
                duration_sec = 300
                print(f"[{room_id}] Fehlerhafte Antwort – Standarddauer 300s verwendet.")

            # Falls alter Timer existiert: abbrechen (zur Sicherheit)
            if room_id in active_timers:
                old_task = active_timers.pop(room_id)
                old_task.cancel()
                print(f"[{room_id}] Alter Timer abgebrochen.")

            # Neuen Timer starten
            timer_task = asyncio.create_task(stop_after_timeout(duration_sec, room_id))
            active_timers[room_id] = timer_task

        except Exception as e:
            print(f"[{room_id}] Fehler beim Starten des Timers: {e}")


async def send_song_title(song_title):
    """
    Sends the given song title to all connected BLE clients.

    Args:
        song_title (str): The song title to send.
    """
    for room_id, client in clients.items():
        try:
            uuids = generate_uuids(room_id)
            if client and client.is_connected:
                print(f"[+] Sending song title to {room_id}: {song_title}")
                await client.write_gatt_char(uuids["SONG_TITLE_UUID"], song_title.encode("utf-8"))
            else:
                print(f"[!] BLE device for {room_id} not connected.")
        except Exception as e:
            print(f"[!] Failed to send song title to {room_id}: {e}")


info_functions = [
    send_night_mode,
    send_timed_nightmode,
    send_eco_mode,
    send_default_mode,
    send_next_timed_playback,
    send_current_playlist_name,
    # send_next_song

]


async def button_handler(sender, data, room_id):
    """
    Handles button press BLE notifications for a specific room.

    Args:
        sender: The BLE sender.
        data (bytes): The data received from the BLE device.
        room_id (str): The room ID associated with the BLE device.
    """
    global info_index
    button_state = int.from_bytes(data, byteorder="little")
    try:
        if button_state == 1:
            print("Play gedrückt!")

            try:
                response = requests.get(f"{API_MANAGER_URL}/current-playlist-id", timeout=5)
                response.raise_for_status()
                playlist_id = response.json()  # <- Direkt Integer

                if not isinstance(playlist_id, int):
                    playlist_id = 0
                    print("Unerwartete Antwort: Playlist-ID ist Null (Fallback Default-Playlist)")


            except requests.RequestException as e:
                print(f"Fehler beim Abrufen der aktuellen Playlist-ID: {e}")
                raise HTTPException(status_code=502, detail="Fehler beim Abrufen der Playlist-ID")

            response = requests.post(f"{API_MANAGER_URL}/playlist/{playlist_id}/start", timeout=10)

            try:
                response_json = response.json()
            except ValueError:
                try:
                    response_json = json.loads(response.text)
                except json.JSONDecodeError:
                    response_json = None  # Fallback, falls auch das Parsing fehlschlägt

            if isinstance(response_json, dict):
                print("Status:", response_json.get("status"))
                future = asyncio.run_coroutine_threadsafe(send_song_title(response_json.get("status")), loop)

            requests.post(f"{API_MANAGER_URL}/play_in_cluster", timeout=10)
        elif button_state == 2:
            print("Stop gedrückt!")
            requests.get(STOP_SERVICE_URL, timeout=2)
            future = asyncio.run_coroutine_threadsafe(send_song_title("Stop Playback"), loop)
        elif button_state == 3:
            try:
                response = requests.post(f"{API_MANAGER_URL}/skip_in_cluster", timeout=2)

                if response.status_code != 200:
                    print(f"[!] /skip_in_cluster fehlgeschlagen mit Status: {response.status_code}")
                    print("[~] Fallback: Rufe lokalen Skip-Service auf ...")
                    requests.get(SKIP_SERVICE_URL, timeout=2)

            except requests.RequestException as e:
                print(f"[!] Fehler beim Aufruf von /skip_in_cluster: {e}")
                print("[~] Fallback: Rufe lokalen Skip-Service auf ...")
                requests.get(SKIP_SERVICE_URL, timeout=2)
        elif button_state == 4:
            print("Info gedrückt!")
            if info_functions:
                current_func = info_functions[info_index % len(info_functions)]
                current_func(room_id)
                info_index += 1
            else:
                print("Keine Info-Funktionen definiert.")
        elif button_state == 5:
            print("Toggle Nightmode gedrückt!")
            requests.get(f"{API_MANAGER_URL}/toggle-night-mode?room_id={room_id}", timeout=10)
            send_night_mode(room_id)
    except requests.exceptions.RequestException as e:
        print(f"[!] Button action failed: {e}")


@app.route("/send_song_title", methods=["POST"])
def send_song_title_api():
    """
    Flask route to send a song title to all connected BLE clients.

    Returns:
        flask.Response: A JSON response indicating success or error.
    """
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


async def ble_main_for_room(room_id, device_address):
    """
    Main BLE loop for a specific room. Handles connection, notification subscriptions, and reconnection.

    Args:
        room_id (str): The room ID.
        device_address (str): The BLE device address.
    """
    global clients
    client = None
    try:
        while True:
            try:
                print(f"[BLE] Connecting to {room_id} ({device_address})...")
                client = BleakClient(device_address)
                await client.connect()
                clients[room_id] = client
                uuids = generate_uuids(room_id)
                print(f"Connected to {device_address} for room {room_id}")
                future = asyncio.run_coroutine_threadsafe(send_iterating_info("connected success", room_id), loop)

                await client.start_notify(uuids["MOTION_UUID"],
                                          lambda sender, data: asyncio.create_task(
                                              motion_handler(sender, data, room_id)))

                await client.start_notify(uuids["BUTTON_UUID"],
                                          lambda sender, data: asyncio.create_task(
                                              button_handler(sender, data, room_id)))

                while await client.is_connected():
                    await asyncio.sleep(1)

            except asyncio.CancelledError:
                # Task wurde abgebrochen -> sauber disconnecten und raus
                print(f"[BLE] Task für Raum {room_id} wurde abgebrochen.")
                raise  # Damit es im äußeren try aufgefangen wird

            except Exception as e:
                print(f"BLE error for {room_id}: {e}")

            finally:
                if client and client.is_connected:
                    try:
                        await client.disconnect()
                    except Exception as e:
                        print(f"Error disconnecting {room_id}: {e}")

            print(f"Retrying {room_id} connection in {RECONNECT_DELAY} seconds...")
            await asyncio.sleep(RECONNECT_DELAY)

    except asyncio.CancelledError:
        # Hier kann noch Cleanup oder Logging gemacht werden, falls gewünscht
        clients.pop(room_id, None)
        if client and client.is_connected:
            try:
                await client.disconnect()
            except Exception as e:
                print(f"Error disconnecting on cancel {room_id}: {e}")
        print(f"[BLE] BLE task for room {room_id} terminated.")


def run_ble():
    """
    Starts the BLE event loop and creates BLE tasks for all configured devices.
    """
    asyncio.set_event_loop(loop)
    for config in DEVICE_CONFIGS:
        room_id = config["room_id"]
        address = config["address"]
        loop.create_task(ble_main_for_room(room_id, address))
    loop.run_forever()


def run_flask():
    """
    Starts the Flask web server.
    """
    app.run(host="0.0.0.0", port=8000)


if __name__ == "__main__":
    """
    Main entry point. Loads device configs, starts BLE thread, and runs Flask server.
    """
    load_device_configs()

    ble_thread = threading.Thread(target=run_ble)
    ble_thread.daemon = True
    ble_thread.start()
    run_flask()