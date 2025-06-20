# =========================
# Imports and Dependencies
# =========================
import os
import requests
import time
import sys
import logging
from flask import Flask, jsonify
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
from datetime import datetime, date, timedelta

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
        """
        Redirects stdout and stderr to the logger.
        """
        def __init__(self, logger):
            self.logger = logger

        def write(self, message):
            """
            Writes a message to the logger if it is not empty.
            """
            if message.strip():
                self.logger.info(message.strip())

        def flush(self):
            """
            Required for compatibility with the file-like interface.
            """
            pass

    sys.stdout = PrintLogger(logging.getLogger())
    sys.stderr = PrintLogger(logging.getLogger())

# =========================
# Environment Variables
# =========================
API_SYNC_ENDPOINT = os.getenv("API_SYNC_ENDPOINT", "http://groovetrail-api:8000")
DATABASE_URL = os.getenv("DATABASE_URL", "postgresql://username:password@localhost/dbname")
SCHEDULE_URL = os.getenv("SCHEDULE_URL", "http://groovetrail-scheduler:6000/schedule/timed-playback")

# =========================
# Database Initialization
# =========================
def init_db():
    """
    Initializes the database by creating all tables defined in the models.

    Returns:
        engine: SQLAlchemy engine object for database connection.
    """
    engine = create_engine(DATABASE_URL)
    Base.metadata.create_all(bind=engine)
    return engine

# =========================
# Data Fetching
# =========================
def fetch_data_from_webserver():
    """
    Fetches data from the web server's sync endpoint.

    Returns:
        dict: JSON response from the web server if successful, None otherwise.
    """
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
def save_cluster_data_to_database(session, data):
    """
    Saves cluster data to the database, including playlists, rooms, and modes.

    Args:
        session: SQLAlchemy session object.
        data (dict): Cluster data fetched from the web server.

    Raises:
        ValueError: If the data format is invalid.
        Exception: For any other errors during database operations.
    """
    data = data.get("response")
    try:
        if "clusterId" not in data:
            raise ValueError("Invalid data format. Missing 'clusterId'.")

        # Sync Cluster
        cluster = session.get(Cluster, data["clusterId"]) or Cluster(id=data["clusterId"])
        cluster.mode = data.get("clusterMode")
        session.merge(cluster)
        print("Cluster data merged into the database.")

        # Sync Playlists
        handle_playlist_sync(session, data.get("defaultPlaylist"), default=True)
        handle_playlist_sync(session, data.get("currentPlaylist"), default=False)

        # Sync Rooms
        rooms = data.get("rooms", [])
        for room_data in rooms:
            handle_room_config(session, room_data)

        session.commit()
        print("Cluster data successfully saved to the database.")

    except Exception as e:
        session.rollback()
        print(f"Error saving cluster data to the database: {e}")
        raise

def handle_playlist_sync(session, playlist_data, default=False):
    """
    Synchronizes playlist data with the database.

    Args:
        session: SQLAlchemy session object.
        playlist_data (dict): Playlist data to sync.
        default (bool): Whether the playlist is the default playlist.
    """
    if not playlist_data:
        print(f"{'Default' if default else 'Current'} Playlist not provided.")
        return

    playlist_id = playlist_data["id"]
    print(f"Fetching {'default' if default else 'current'} playlist {playlist_id}...")
    response = requests.get(f"{API_SYNC_ENDPOINT}/fetch-playlist/{playlist_id}", timeout=10)

    if response.status_code != 200:
        print(f"Failed to fetch playlist {playlist_id}: {response.status_code}")
        return

    # Update playlist metadata
    playlist = session.get(Playlist, playlist_id) or Playlist(id=playlist_id)
    playlist.default = default
    session.merge(playlist)
    session.commit()
    print(f"Playlist {playlist_id} synced with the database.")

def handle_room_config(session, room_data):
    """
    Configures room data, including modes and timed playbacks.

    Args:
        session: SQLAlchemy session object.
        room_data (dict): Room configuration data.
    """
    room_id = room_data["id"]
    room_name = room_data.get("name", f"Room {room_id}")
    sensor_station_address = room_data.get("sensorStationMacAddress")

    room = session.get(Room, room_id)
    if not room:
        room = Room(id=room_id, name=room_name, sensor_station_address=sensor_station_address)
        session.add(room)
    else:
        room.name = room_name
        room.sensor_station_address = sensor_station_address

    mode_config = room_data.get("modeConfig", {})
    if not mode_config:
        return

    print(f"Processing room {room_id} with modeConfig: {mode_config}")

    # Eco Mode
    eco_status = mode_config.get("eco", False)
    eco_mode = session.query(EcoMode).filter_by(room_id=room_id).first() or EcoMode(room_id=room_id)
    eco_mode.status = eco_status
    session.merge(eco_mode)

    # Night Mode
    night_mode_status = mode_config.get("nightMode", False)
    night_start = mode_config.get("nightStartTime")
    night_end = mode_config.get("nightEndTime")

    try:
        start_time = datetime.strptime(night_start, "%H:%M:%S").time() if night_start else None
        end_time = datetime.strptime(night_end, "%H:%M:%S").time() if night_end else None
    except ValueError as ve:
        print(f"Invalid night mode time for room {room_id}: {ve}")
        start_time, end_time = None, None

    night_mode = session.query(NightMode).filter_by(room_id=room_id).first() or NightMode(room_id=room_id)
    night_mode.status = night_mode_status
    night_mode.start_time = start_time
    night_mode.end_time = end_time
    session.merge(night_mode)

    # Timed Playbacks
    existing_tp_ids = {tp.id for tp in session.query(TimedPlayback).filter_by(room_id=room_id).all()}
    new_tp_ids = {tp["id"] for tp in mode_config.get("assignedTimedPlaybacks", [])}

    # Remove outdated timed playbacks
    print(f"Existing TimedPlayback IDs for room {room_id}: {existing_tp_ids}")
    for tp_id in existing_tp_ids - new_tp_ids:
        print(f"Removing outdated TimedPlayback {tp_id} for room {room_id}.")
        try:
            response = requests.delete(f"{SCHEDULE_URL}/{tp_id}")
            if response.status_code == 200:
                print(f"Scheduled TimedPlayback {tp_id}")
            else:
                print(f"Failed to schedule playback {tp_id}: {response.status_code} - {response.text}")
        except Exception as e:
            print(f"Error while scheduling playback {tp_id}: {e}")
        session.delete(session.get(TimedPlayback, tp_id))
        print(f"Removed outdated TimedPlayback {tp_id} for room {room_id}.")

    # Add or update timed playbacks
    for tp in mode_config.get("assignedTimedPlaybacks", []):
        try:
            start = datetime.combine(date.today(), datetime.strptime(tp["startTime"], "%H:%M:%S").time()) if tp.get(
                "startTime") else None
            end = datetime.combine(date.today(), datetime.strptime(tp["endTime"], "%H:%M:%S").time()) if tp.get(
                "endTime") else None
            if start and end and end <= start:
                end += timedelta(days=1)
        except ValueError as ve:
            print(f"Invalid time format in TimedPlayback {tp['id']}: {ve}")
            continue

        # Playlist existence check and fetch if missing
        playlist_id = tp["playlistId"]
        playlist = session.get(Playlist, playlist_id)
        if not playlist:
            print(f"Playlist {playlist_id} not found in DB. Fetching from API...")
            try:
                response = requests.get(f"{API_SYNC_ENDPOINT}/fetch-playlist/{playlist_id}", timeout=10)
                if response.status_code == 200:
                    print(f"Playlist {playlist_id} fetched and saved.")
                else:
                    print(f"Failed to fetch playlist {playlist_id}: {response.status_code} - {response.text}")
            except Exception as e:
                print(f"Error fetching playlist {playlist_id}: {e}")

        tp_obj = session.get(TimedPlayback, tp["id"]) or TimedPlayback(id=tp["id"])
        tp_obj.start_time = start
        tp_obj.end_time = end
        tp_obj.room_id = room_id
        tp_obj.playlist_id = tp["playlistId"]
        session.merge(tp_obj)
        session.commit()
        print(f"Scheduled TimedPlayback {tp['id']} for room {room_id}.")

        try:
            response = requests.post(f"{SCHEDULE_URL}/{tp['id']}")
            if response.status_code == 200:
                print(f"Scheduled TimedPlayback {tp['id']}")
            else:
                print(f"Failed to schedule playback {tp['id']}: {response.status_code} - {response.text}")
        except Exception as e:
            print(f"Error while scheduling playback {tp['id']}: {e}")

# =========================
# Initialization Routine
# =========================
def initialize_app(retry_delay=10, max_retries=5, sync_interval=300):
    """
    Initializes the application by setting up the database and performing periodic data syncs.

    Args:
        retry_delay (int): Delay in seconds between retries for initial data fetch.
        max_retries (int): Maximum number of retries for initial data fetch.
        sync_interval (int): Interval in seconds for periodic data syncs.
    """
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

        # Periodic sync every sync_interval seconds (5 minutes)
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
    """
    Entry point for the database initialization script.
    """
    initialize_app()