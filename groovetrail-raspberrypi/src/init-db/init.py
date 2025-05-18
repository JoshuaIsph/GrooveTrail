import os
import requests
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker
from sqlalchemy.exc import SQLAlchemyError
import time
from models import (
    Base,
    Cluster,
    Playlist,
    Song,
    TimedPlayback,
    Room,
)

import logging
import sys

LOG_TO_FILE = os.getenv("LOG_TO_FILE", "1") == "1"  # Standardmäßig aktiv

# Optional: stdout/stderr auf Logger umleiten – nur wenn LOG_TO_FILE aktiv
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

# Load configuration from conf.yml
def load_config():
    # Get the path to the conf.yml file located in /app/conf/
    config_path = os.path.join(os.path.dirname(__file__), 'conf', 'conf.yml')

API_SYNC_ENDPOINT = os.getenv("API_SYNC_ENDPOINT", "http://groovetrail-api:8000")
DATABASE_URL = os.getenv("DATABASE_URL", "postgresql://username:password@localhost/dbname")
SCHEDULE_URL = os.getenv("SCHEDULE_URL", "http://localhost:6000/schedule/timed-playback")

# -------------------------------
# Database Initialization
# -------------------------------

def init_db():
    """
    Initializes the database and creates all tables.
    """
    engine = create_engine(DATABASE_URL)
    Base.metadata.create_all(bind=engine)
    return engine

# -------------------------------
# Data Fetching
# -------------------------------

def fetch_data_from_webserver():
    """
    Fetches cluster data from the web server's sync endpoint.
    Returns the JSON response or None if an error occurs.
    """
    try:
        print(f"Fetching data from {API_SYNC_ENDPOINT}...")
        response = requests.get(API_SYNC_ENDPOINT + "/sync", timeout=10)
        response.raise_for_status()
        print("Data successfully fetched from the web server.")
        return response.json()
    except requests.RequestException as e:
        print(f"Error connecting to the web server: {e}")
        return None

# -------------------------------
# Data Persistence
# -------------------------------
def save_cluster_data_to_database(session, data):
    """
    Saves the fetched cluster data to the database.
    Handles cluster, playlists, multiple timed playbacks, and scheduling.
    """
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
                

            # Try fetching again after sync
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

        # Save multiple timed playbacks
        timed_playbacks = data.get("timedPlayback")
        if timed_playbacks and isinstance(timed_playbacks, list):
            for tp in timed_playbacks:
                room_id = tp["room_id"]

                # Ensure room exists
                if not session.get(Room, room_id):
                    session.add(Room(id=room_id, name=f"Room {room_id}"))

                # Save TimedPlayback
                session.merge(TimedPlayback(
                    id=tp["id"],
                    start_time=tp["start_time"],
                    end_time=tp["end_time"],
                    room_id=room_id,
                    playlist_id=tp["playlist_id"]
                ))

                # Commit before scheduling
                session.commit()

                # Trigger scheduling
                try:
                    response = requests.post(f"{SCHEDULE_URL}/{tp['id']}", timeout=5)
                    if response.status_code == 200:
                        print(f"Scheduled TimedPlayback {tp['id']}")
                    else:
                        print(f"Failed to schedule playback {tp['id']}: {response.status_code} - {response.text}")
                except Exception as e:
                    print(f"Error while scheduling playback {tp['id']}: {e}")
        else:
            session.commit()
            print("No timed playbacks to process.")

        print("Cluster data successfully saved to the database.")

    except Exception as e:
        session.rollback()
        print(f"Error saving cluster data to the database: {e}")
        raise

# -------------------------------
# Application Entry Point
# -------------------------------

def initialize_app(use_mock=False, retry_delay=10, max_retries=5):
    """
    Main initialization routine.
    Connects to the database, fetches data from the web server, and saves it.
    Retries fetching data if necessary.
    """
    try:
        engine = init_db()
        Session = sessionmaker(bind=engine)
        session = Session()
        # Optionally load songs from folder as playlist
        # load_songs_from_folder_as_playlist(session, "/app/music", "Folder Playlist")
        retries = 0
        data = None
        time.sleep(retry_delay)
        print("sleeping for 10 seconds before fetching data...")
        while retries < max_retries:
            data = fetch_data_from_webserver()
            if data:
                break
            else:
                retries += 1
                print(f"Retrying in {retry_delay} seconds... (Attempt {retries}/{max_retries})")
                time.sleep(retry_delay)

        if data:
            save_cluster_data_to_database(session, data)
        else:
            print("No data fetched after maximum retries. Initialization aborted.")

    except Exception as e:
        print(f"Error during initialization: {e}")

# -------------------------------
# Script Execution
# -------------------------------

if __name__ == "__main__":
    initialize_app(use_mock=False)
