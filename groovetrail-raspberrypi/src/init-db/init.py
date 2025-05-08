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
API_SYNC_ENDPOINT = os.getenv("API_SYNC_ENDPOINT", "http://groovetrail-api:8000/sync")
DATABASE_URL = os.getenv("DATABASE_URL", "postgresql://username:password@localhost/dbname")


# Database initialization
def init_db():
    engine = create_engine(DATABASE_URL)
    Base.metadata.create_all(bind=engine)
    return engine


def fetch_data_from_webserver():
    try:
        print(f"Fetching data from {API_SYNC_ENDPOINT}...")
        response = requests.get(API_SYNC_ENDPOINT, timeout=10)
        response.raise_for_status()
        print("Data successfully fetched from the web server.")
        return response.json()
    except requests.RequestException as e:
        print(f"Error connecting to the web server: {e}")
        return None

def save_playlist(session, playlist_data):
    # Try to retrieve existing playlist from the DB
    existing_playlist = session.get(Playlist, playlist_data["id"])

    if existing_playlist:
        # Update fields
        existing_playlist.name = playlist_data["name"]
        existing_playlist.description = playlist_data.get("description")
        existing_playlist.state = playlist_data.get("state")
        playlist = existing_playlist
    else:
        # Create new if not found
        playlist = Playlist(
            id=playlist_data["id"],
            name=playlist_data["name"],
            description=playlist_data.get("description"),
            state=playlist_data.get("state")
        )
        session.add(playlist)

    # Clear and re-add songs to ensure accurate sync
    playlist.songs.clear()

    for song_data in playlist_data.get("songs", []):
        title = song_data.get("title") or song_data.get("name")
        if not title:
            raise ValueError(f"Missing title or name in song data: {song_data}")

        # Try to retrieve existing song or create new
        song = session.get(Song, song_data["id"])
        if song:
            song.title = title
            song.artist = song_data.get("artist", "Unknown Artist")
            song.duration_seconds = song_data.get("duration_seconds") or int(song_data.get("duration", 0))
        else:
            song = Song(
                id=song_data["id"],
                title=title,
                artist=song_data.get("artist", "Unknown Artist"),
                duration_seconds=song_data.get("duration_seconds") or int(song_data.get("duration", 0))
            )
            session.add(song)

        playlist.songs.append(song)

    return playlist

# Save all cluster-related data
def save_cluster_data_to_database(session, data):
    try:
        if "clusterId" not in data:
            raise ValueError("Invalid data format. Missing 'clusterId'.")

        cluster = Cluster(
            id=data["clusterId"],
            mode=data.get("clusterMode")
        )
        session.merge(cluster)

        if "defaultPlaylist" in data:
            save_playlist(session, data["defaultPlaylist"])

        if "currentPlaylist" in data:
            save_playlist(session, data["currentPlaylist"])

        if "timedPlayback" in data:
            tp = data["timedPlayback"]

            # Create the room if it doesn't exist
            room_id = tp["room_id"]
            if not session.get(Room, room_id):
                room = Room(id=room_id, name=f"Room {room_id}")
                session.add(room)

            timed_playback = TimedPlayback(
                id=tp["id"],
                start_time=tp["start_time"],
                end_time=tp["end_time"],
                room_id=room_id,
                playlist_id=tp["playlist_id"]
            )
            session.merge(timed_playback)

        session.commit()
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
                song = Song(
                    title=title,
                    artist="Unknown Artist",
                    duration_seconds=0  # could extract real duration later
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
