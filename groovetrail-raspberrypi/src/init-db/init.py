# =========================
# Imports and Dependencies
# =========================
import os
import requests
import time
import signal
import sys
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker
from models import Base, Cluster, Playlist, Song, TimedPlayback, Room

# =========================
# Configuration
# =========================
API_SYNC_ENDPOINT = os.getenv("API_SYNC_ENDPOINT", "http://groovetrail-api:8000")
DATABASE_URL = os.getenv("DATABASE_URL", "postgresql://username:password@localhost/dbname")
SYNC_INTERVAL = 600  # 10 minutes in seconds

# =========================
# Database Setup
# =========================
engine = create_engine(DATABASE_URL)
Session = sessionmaker(bind=engine)

def init_db():
    """Initialize the database and create tables if they don't exist."""
    Base.metadata.create_all(bind=engine)

# =========================
# Data Fetching
# =========================
def fetch_data_from_webserver():
    """Fetch cluster data from the web server."""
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
    Save cluster data to the database.
    Handles cluster, playlists, and timed playback.
    """
    data = data.get("response")
    try:
        if "clusterId" not in data:
            raise ValueError("Invalid data format. Missing 'clusterId'.")

        # Save or update cluster
        cluster = Cluster(id=data["clusterId"], mode=data.get("clusterMode"))
        session.merge(cluster)

        # Fetch playlists if present
        for key in ("defaultPlaylist", "currentPlaylist"):
            playlist = data.get(key)
            if playlist:
                print(f"Fetching {key}...")
                requests.get(f"{API_SYNC_ENDPOINT}/fetch-playlist/{playlist['id']}", timeout=10)

        # Save timed playback if present
        tp = data.get("timedPlayback")
        if tp:
            room_id = tp["room_id"]
            if not session.get(Room, room_id):
                session.add(Room(id=room_id, name=f"Room {room_id}"))
            session.merge(TimedPlayback(
                id=tp["id"],
                start_time=tp["start_time"],
                end_time=tp["end_time"],
                room_id=room_id,
                playlist_id=tp["playlist_id"]
            ))

        session.commit()
        print("Cluster data saved successfully.")
    except Exception as e:
        session.rollback()
        print(f"Error saving data: {e}")
        raise

# =========================
# Graceful Shutdown Handling
# =========================
running = True
def signal_handler(sig, frame):
    """Handle termination signals for graceful shutdown."""
    global running
    print("Received termination signal. Exiting gracefully...")
    running = False

signal.signal(signal.SIGINT, signal_handler)
signal.signal(signal.SIGTERM, signal_handler)

# =========================
# Main Periodic Sync Loop
# =========================
def main_loop():
    """Main loop to periodically sync data from the web server."""
    init_db()
    while running:
        print("Starting sync cycle...")
        session = Session()
        try:
            data = fetch_data_from_webserver()
            if data:
                save_cluster_data_to_database(session, data)
            else:
                print("No data fetched.")
        except Exception as e:
            print(f"Sync error: {e}")
        finally:
            session.close()

        if running:
            print(f"Sleeping for {SYNC_INTERVAL} seconds...\n")
            time.sleep(SYNC_INTERVAL)

# =========================
# Entry Point
# =========================
if __name__ == "__main__":
    main_loop()
