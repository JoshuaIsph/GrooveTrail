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

# Configuration

API_SYNC_ENDPOINT = os.getenv("API_SYNC_ENDPOINT", "http://groovetrail-api:8000")
DATABASE_URL = os.getenv("DATABASE_URL", "postgresql://username:password@localhost/dbname")
SCHEDULE_URL = os.getenv("SCHEDULE_URL", "http://localhost:6000/schedule/timed-playback")
# -------------------------------
# Helper Functions
# -------------------------------

# Database initialization
def init_db():
    engine = create_engine(DATABASE_URL)
    Base.metadata.create_all(bind=engine)
    return engine


def fetch_data_from_webserver():
    try:
        print(f"Fetching data from {API_SYNC_ENDPOINT}...")
        response = requests.get(API_SYNC_ENDPOINT+"/sync", timeout=10)
        response.raise_for_status()
        print("Data successfully fetched from the web server.")
        return response.json()
    except requests.RequestException as e:
        print(f"Error connecting to the web server: {e}")
        return None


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

        # Fetch and save default playlist
        default_playlist = data.get("defaultPlaylist")
        if default_playlist is not None:
            playlist_id = default_playlist["id"]
            print(f"Fetching default playlist {playlist_id}...")
            requests.get(f"{API_SYNC_ENDPOINT}/fetch-playlist/{playlist_id}", timeout=10)
        else:
            print("Default Playlist not accessible.")

        # Fetch and save current playlist
        current_playlist = data.get("currentPlaylist")
        if current_playlist is not None:
            playlist_id = current_playlist["id"]
            print(f"Fetching current playlist {playlist_id}...")
            requests.get(f"{API_SYNC_ENDPOINT}/fetch-playlist/{playlist_id}", timeout=10)
        else:
            print("Current Playlist not accessible.")

        # Save timed playback if present
        tp = data.get("timedPlayback")
        if tp:
            room_id = tp["room_id"]

            # Ensure room exists
            if not session.get(Room, room_id):
                session.add(Room(id=room_id, name=f"Room {room_id}"))

            # Save or update TimedPlayback
            session.merge(TimedPlayback(
                id=tp["id"],
                start_time=tp["start_time"],
                end_time=tp["end_time"],
                room_id=room_id,
                playlist_id=tp["playlist_id"]
            ))

        # Commit all DB changes
        session.commit()
        print("Cluster data successfully saved to the database.")

        # After commit, trigger timed playback scheduling if applicable
        if tp:
            try:
                response = requests.get(f"{SCHEDULE_URL}/{tp['id']}")
                if response.status_code == 200:
                    print(f"Scheduled TimedPlayback {tp['id']}")
                else:
                    print(f"Failed to schedule playback {tp['id']}: {response.status_code} - {response.text}")
            except Exception as e:
                print(f"Error while scheduling playback: {e}")

    except Exception as e:
        session.rollback()
        print(f"Error saving cluster data to the database: {e}")
        raise

    # Save timed playback if present
    tp = data.get("timedPlayback")
    if tp:
        room_id = tp["room_id"]

        # Create room if not exists
        if not session.get(Room, room_id):
            session.add(Room(id=room_id, name=f"Room {room_id}"))

        # Save or update the TimedPlayback
        session.merge(TimedPlayback(
            id=tp["id"],
            start_time=tp["start_time"],
            end_time=tp["end_time"],
            room_id=room_id,
            playlist_id=tp["playlist_id"]
        ))

        # Commit DB changes before triggering scheduling
        session.commit()

        # Trigger the /schedule/timed-playback/<id> endpoint
        try:
            schedule_url = f"{SCHEDULE_URL}/{tp['id']}"
            response = requests.post(schedule_url)
            if response.status_code == 200:
                print(f"Scheduled TimedPlayback {tp['id']}")
            else:
                print(f"Failed to schedule playback {tp['id']}: {response.status_code} - {response.text}")
        except Exception as e:
            print(f"Error while scheduling playback: {e}")

            print("Cluster data successfully saved to the database.")

        except Exception as e:
            session.rollback()
            print(f"Error saving cluster data to the database: {e}")
            raise



# Load MP3s from a folder as a playlist
def load_songs_from_folder_as_playlist(session, folder_path, playlist_name="Folder Playlist"):
    try:
        if not os.path.exists(folder_path):
            print(f"Folder '{folder_path}' does not exist.")
            return

        playlist = Playlist(name=playlist_name, description="Auto-generated playlist")
        session.add(playlist)

        for filename in os.listdir(folder_path):
            if filename.endswith(".mp3"):
                title = os.path.splitext(filename)[0]
                file_path = os.path.join(folder_path, filename)
                song = Song(
                    title=title,
                    artist="Unknown Artist",
                    duration_seconds=0,  # could extract real duration later
                    file_path=file_path  # Save the file path
                )
                session.add(song)
                playlist.songs.append(song)

        session.commit()
        print(f"Playlist '{playlist_name}' created successfully from '{folder_path}'.")

    except Exception as e:
        session.rollback()
        print(f"Error loading songs from folder: {e}")


# Mock server response (for testing)
def mock_server_response():
    return {
        "clusterId": 1,
        "clusterMode": "AUTO",
        "timedPlayback": {
            "id": 1,
            "start_time": "08:00",
            "end_time": "10:00",
            "room_id": 1,
            "playlist_id": 1
        },
        "defaultPlaylist": {
            "id": 1,
            "name": "Default Playlist",
            "description": "This is the default playlist.",
            "state": "PUBLIC",
            "songs": [
                {"id": 101, "title": "Song A", "artist": "Artist X", "duration_seconds": 210},
                {"id": 102, "title": "Song B", "artist": "Artist Y", "duration_seconds": 180}
            ]
        },
        "currentPlaylist": {
            "id": 2,
            "name": "Current Playlist",
            "description": "This is the current playlist.",
            "state": "PRIVATE",
            "songs": [
                {"id": 103, "title": "Song C", "artist": "Artist Z", "duration_seconds": 200},
                {"id": 104, "title": "Song D", "artist": "Artist W", "duration_seconds": 240}
            ]
        }
    }


# App entry point

def initialize_app(use_mock=False, retry_delay=10, max_retries=5):
    try:
        engine = init_db()
        Session = sessionmaker(bind=engine)
        session = Session()
        #load_songs_from_folder_as_playlist(session, "/app/music", "Folder Playlist")
        retries = 0
        data = None
        time.sleep(retry_delay)
        print("sleeping for 10 seconds before fetching data...")
        while retries < max_retries:
            data = mock_server_response() if use_mock else fetch_data_from_webserver()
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


if __name__ == "__main__":
    
    initialize_app(use_mock=False)
