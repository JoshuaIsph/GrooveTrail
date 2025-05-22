# =========================
# Imports and Dependencies
# =========================
import os
import requests
import time
import sys
import logging
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker
from sqlalchemy.exc import SQLAlchemyError
from models import (
    Base,
    Cluster,
    Playlist,
    Song,
    TimedPlayback,
    Room,
    NightMode,
    EcoMode,
)

# =========================
# Logging Setup
# =========================
LOG_TO_FILE = os.getenv("LOG_TO_FILE", "1") == "1"

if LOG_TO_FILE:
    logging.basicConfig(
        filename="/var/log/groovetrail/groovetrail.log",
        level=logging.INFO,
        format='[db_init] %(asctime)s - %(levelname)s - %(message)s',
    )

    class PrintLogger:
        def __init__(self, logger):
            self.logger = logger

        def write(self, message):
            if message.strip():
                self.logger.info(message.strip())

        def flush(self):
            pass

    sys.stdout = PrintLogger(logging.getLogger())
    sys.stderr = PrintLogger(logging.getLogger())

# =========================
# Environment Variables
# =========================
API_SYNC_ENDPOINT = os.getenv("API_SYNC_ENDPOINT", "http://groovetrail-api:8000")
DATABASE_URL = os.getenv("DATABASE_URL", "postgresql://username:password@localhost/dbname")
SCHEDULE_URL = os.getenv("SCHEDULE_URL", "http://localhost:6000/schedule/timed-playback")

# =========================
# Database Initialization
# =========================
def init_db():
    engine = create_engine(DATABASE_URL)
    Base.metadata.create_all(bind=engine)
    return engine

# =========================
# Data Fetching
# =========================
def fetch_data_from_webserver():
    try:
        print(f"Fetching data from {API_SYNC_ENDPOINT}...")
        response = requests.get(f"{API_SYNC_ENDPOINT}/sync", timeout=10)
        response.raise_for_status()
        print("Data successfully fetched from the web server.")
        return response.json()
    except requests.RequestException as e:
        print(f"Error connecting to the web server: {e}")
        return None

# =========================
# Data Persistence
# =========================
from datetime import datetime

def save_cluster_data_to_database(session, data):
    data = data.get("response")
    try:
        if "clusterId" not in data:
            raise ValueError("Invalid data format. Missing 'clusterId'.")

        # Save cluster info
        cluster = Cluster(
            id=data["clusterId"],
            mode=data.get("clusterMode")
        )
        session.merge(cluster)
        print("Cluster data merged into the database.")

        # Save default playlist
        default_playlist = data.get("defaultPlaylist")
        if default_playlist:
            playlist_id = default_playlist["id"]
            print(f"Fetching default playlist {playlist_id}...")
            response = requests.get(f"{API_SYNC_ENDPOINT}/fetch-playlist/{playlist_id}", timeout=10)
            if response.status_code != 200:
                print(f"Failed to fetch playlist {playlist_id}: {response.status_code}")

            for attempt in range(5):
                session.expire_all()
                playlist = session.get(Playlist, playlist_id)
                if playlist:
                    break
                time.sleep(1)

            if playlist:
                playlist.default = True
                session.add(playlist)
                session.commit()
                print(f"Set playlist {playlist_id} as default in the database.")
            else:
                print(f"Default Playlist {playlist_id} not found after sync.")
        else:
            print("Default Playlist not provided.")

        # Save current playlist
        current_playlist = data.get("currentPlaylist")
        if current_playlist:
            playlist_id = current_playlist["id"]
            print(f"Fetching current playlist {playlist_id}...")
            response = requests.get(f"{API_SYNC_ENDPOINT}/fetch-playlist/{playlist_id}", timeout=10)
            if response.status_code != 200:
                print(f"Failed to fetch playlist {playlist_id}: {response.status_code}")
        else:
            print("Current Playlist not provided.")

        # Save rooms and their configs
        rooms = data.get("rooms", [])
        for room_data in rooms:
            room_id = room_data["id"]
            room_name = room_data.get("name", f"Room {room_id}")

            room = session.get(Room, room_id)
            if not room:
                room = Room(id=room_id, name=room_name)
                session.add(room)
            else:
                room.name = room_name

            # Save modeConfig
            mode_config = room_data.get("modeConfig", {})
            print(f"Processing room {room_id} with modeConfig: {mode_config}")
            if mode_config:

                print(f"Processing EcoMode for room {room_id}...")
                eco_mode_status = mode_config.get("eco", False)
                eco_mode = session.query(EcoMode).filter_by(room_id=room_id).first()
                if not eco_mode:
                    eco_mode = EcoMode(room_id=room_id)
                eco_mode.status = eco_mode_status
                session.merge(eco_mode)
                print(f"EcoMode for room {room_id} set to {eco_mode_status}")

                night_mode_status = mode_config.get("nightMode", False)
                night_start = mode_config.get("nightStartTime")
                night_end = mode_config.get("nightEndTime")

                # Convert strings to time objects
                start_time = datetime.strptime(night_start, "%H:%M:%S").time() if night_start else None
                end_time = datetime.strptime(night_end, "%H:%M:%S").time() if night_end else None

                night_mode = session.query(NightMode).filter_by(room_id=room_id).first()
                if not night_mode:
                    night_mode = NightMode(room_id=room_id)

                night_mode.status = night_mode_status
                night_mode.start_time = start_time
                night_mode.end_time = end_time

                session.merge(night_mode)

                # Save assigned timed playbacks
                timed_playbacks = mode_config.get("assignedTimedPlaybacks", [])
                for tp in timed_playbacks:
                   
                     # Convert tp["start_time"] and tp["end_time"] to datetime if not None
                    if tp["start_time"]:
                        tp_start_time = datetime.combine(date.today(), datetime.strptime(tp["start_time"], "%H:%M:%S").time())
                    else:
                        tp_start_time = None

                    if tp["end_time"]:
                        tp_end_time = datetime.combine(date.today(), datetime.strptime(tp["end_time"], "%H:%M:%S").time())
                    else:
                        tp_end_time = None

                    tp_obj = TimedPlayback(
                        id=tp["id"],
                        start_time=tp_start_time,
                        end_time=tp_end_time,
                        room_id=room_id,
                        playlist_id=tp["playlist_id"]
                    )
                    session.merge(tp_obj)

                    try:
                        response = requests.post(f"{SCHEDULE_URL}/{tp['id']}", timeout=5)
                        if response.status_code == 200:
                            print(f"Scheduled TimedPlayback {tp['id']}")
                        else:
                            print(f"Failed to schedule playback {tp['id']}: {response.status_code} - {response.text}")
                    except Exception as e:
                        print(f"Error while scheduling playback {tp['id']}: {e}")

        session.commit()
        print("Cluster data successfully saved to the database.")

    except Exception as e:
        session.rollback()
        print(f"Error saving cluster data to the database: {e}")
        raise

# =========================
# Initialization Routine
# =========================
def initialize_app(retry_delay=10, max_retries=5, sync_interval=300):
    try:
        engine = init_db()
        Session = sessionmaker(bind=engine)

        # Initial retry-based fetch
        retries = 0
        data = None


        while retries < max_retries:
            data = fetch_data_from_webserver()
            if data:
                with Session() as session:
                    save_cluster_data_to_database(session, data)
                break
            retries += 1
            print(f"Retrying in {retry_delay} seconds... ({retries}/{max_retries})")
            time.sleep(retry_delay)

        if not data:
            print("No data fetched after retries. Proceeding with periodic syncs anyway.")

        # Periodic sync every `sync_interval` seconds (5 minutes)
        while True:
            print("Waiting for 5 minutes before next sync...")
            time.sleep(sync_interval)
            print("Performing periodic sync...")

            try:
                data = fetch_data_from_webserver()
                if data:
                    with Session() as session:
                        save_cluster_data_to_database(session, data)
                else:
                    print("No data fetched in periodic sync.")
            except Exception as e:
                print(f"Periodic sync failed: {e}")

    except Exception as e:
        print(f"Initialization failed: {e}")

# =========================
# Entry Point
# =========================
if __name__ == "__main__":
    initialize_app()
