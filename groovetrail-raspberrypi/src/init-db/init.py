import os
import requests
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker
from models import (
    Base,
    Speaker,
    Cluster,
    Room,
    Playlist,
    Song,
    TimedPlayback,
    NightMode,
    EcoMode,
    DefaultMode,
    SensorStation,
)

# Configuration
API_SYNC_ENDPOINT = os.getenv("API_SYNC_ENDPOINT", "http://api_manager:8000/sync")
DATABASE_URL = os.getenv("DATABASE_URL", "postgresql://username:password@localhost/dbname")


# Fetch data from the web server's sync endpoint
def fetch_data_from_webserver():
    try:
        print(f"Fetching data from {API_SYNC_ENDPOINT}...")
        response = requests.get(API_SYNC_ENDPOINT, timeout=10)
        if response.status_code == 200:
            print("Data successfully fetched from the web server.")
            return response.json()
        else:
            print(f"Failed to fetch data from web server. Status code: {response.status_code}")
            return None
    except requests.exceptions.RequestException as e:
        print(f"Error connecting to the web server: {e}")
        return None

def save_cluster_data_to_database(session, data):
    try:
        # Validate the fetched data
        if "clusterId" not in data or "defaultPlaylist" not in data:
            raise ValueError("Invalid data format. Missing required fields.")

        # --- Save Cluster ---
        cluster_id = data.get("clusterId")
        cluster_mode = data.get("clusterMode")
        cluster = Cluster(id=cluster_id, mode=cluster_mode)
        session.merge(cluster)

        # --- Save Default Playlist ---
        default_playlist_data = data.get("defaultPlaylist")
        if default_playlist_data:
            default_playlist = Playlist(
                id=default_playlist_data["id"],
                name=default_playlist_data["name"],
                description=default_playlist_data["description"],
                state=default_playlist_data["state"]
            )
            session.merge(default_playlist)

            # Save songs associated with the default playlist
            for song_data in default_playlist_data.get("songs", []):
                song = Song(
                    id=song_data["id"],
                    title=song_data["title"],
                    artist=song_data["artist"],
                    duration_seconds=song_data.get("duration_seconds", 0)
                )
                session.merge(song)
                default_playlist.songs.append(song)

        session.commit()
        print("Cluster data successfully saved to the database.")

    except Exception as e:
        print(f"Error saving cluster data to the database: {e}")
        session.rollback()
        raise

    try:
        # --- Save Cluster ---
        cluster_id = data.get("clusterId")
        cluster_mode = data.get("clusterMode")
        cluster = Cluster(id=cluster_id, mode=cluster_mode)
        session.merge(cluster)

        # --- Save Default Playlist ---
        default_playlist_data = data.get("defaultPlaylist")
        if default_playlist_data:
            default_playlist = Playlist(
                id=default_playlist_data["id"],
                name=default_playlist_data["name"],
                description=default_playlist_data["description"],
                state=default_playlist_data["state"]
            )
            session.merge(default_playlist)

            # Save songs associated with the default playlist
            for song_data in default_playlist_data.get("songs", []):
                song = Song(
                    id=song_data["id"],
                    title=song_data["title"],
                    artist=song_data["artist"],
                    duration_seconds=song_data.get("duration_seconds", 0)
                )
                session.merge(song)
                default_playlist.songs.append(song)

        # --- Save Current Playlist ---
        current_playlist_data = data.get("currentPlaylist")
        if current_playlist_data:
            current_playlist = Playlist(
                id=current_playlist_data["id"],
                name=current_playlist_data["name"],
                description=current_playlist_data["description"],
                state=current_playlist_data["state"]
            )
            session.merge(current_playlist)

            # Save songs associated with the current playlist
            for song_data in current_playlist_data.get("songs", []):
                song = Song(
                    id=song_data["id"],
                    title=song_data["title"],
                    artist=song_data["artist"],
                    duration_seconds=song_data.get("duration_seconds", 0)
                )
                session.merge(song)
                current_playlist.songs.append(song)

        # --- Save Timed Playback ---
        timed_playback_data = data.get("timedPlayback")
        if timed_playback_data:
            timed_playback = TimedPlayback(
                id=timed_playback_data["id"],
                start_time=timed_playback_data["start_time"],
                end_time=timed_playback_data["end_time"],
                room_id=timed_playback_data["room_id"],
                playlist_id=timed_playback_data["playlist_id"]
            )
            session.merge(timed_playback)

        session.commit()
        print("Cluster data successfully saved to the database.")

    except Exception as e:
        print(f"Error saving cluster data to the database: {e}")
        session.rollback()

def load_songs_from_folder_as_playlist(session, folder_path, playlist_name="Mock Playlist"):
    """
    Loads all MP3 files from the specified folder and creates a playlist with those songs.
    - folder_path: Path to the folder containing MP3 files.
    - playlist_name: Name of the playlist to create.
    """
    try:
        # Ensure the folder exists
        if not os.path.exists(folder_path):
            print(f"Folder '{folder_path}' does not exist.")
            return

        # Create a new playlist
        playlist = Playlist(name=playlist_name, description="Playlist created from folder songs")
        session.add(playlist)

        # Iterate through all MP3 files in the folder
        for filename in os.listdir(folder_path):
            if filename.endswith(".mp3"):
                # Use the filename (without extension) as the song title
                song_title = os.path.splitext(filename)[0]
                song = Song(
                    title=song_title,
                    artist="Unknown Artist",  # Default artist
                    duration_seconds=0  # Duration can be updated later if needed
                )
                session.add(song)
                playlist.songs.append(song)  # Associate the song with the playlist

        # Commit the changes to the database
        session.commit()
        print(f"Playlist '{playlist_name}' created successfully with songs from '{folder_path}'.")

    except Exception as e:
        print(f"Error loading songs from folder: {e}")
        session.rollback()

def mock_server_response():
    """
    Mocks the response from the server's /sync endpoint.
    Returns a dictionary with the same structure as the expected server response.
    """
    return {
        "clusterId": 1,
        "clusterMode": None,
        "timedPlayback": None,
        "defaultPlaylist": {
            "id": 1,
            "name": "test playlist",
            "description": "this playlist is for testing purposes",
            "state": "PUBLIC",
            "songs": [
                {
                    "id": 11,
                    "name": "Test Song",
                    "artist": "Test Artist",
                    "duration": 1.0,
                    "path": "/test/path"
                }
            ]
        },
        "currentPlaylist": None
    }

    """
    Mocks the response from the server's /sync endpoint.
    Returns a dictionary with the same structure as the expected server response.
    """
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

def initialize_app():
    try:
        # Initialize the database
        engine = init_db()
        Session = sessionmaker(bind=engine)
        session = Session()

        # Fetch data from the web server
        data = mock_server_response()
        load_songs_from_folder_as_playlist(session, "../media/songs", "My Playlist")
        if data:
            # Insert data into the database
            save_cluster_data_to_database(session, data)
        else:
            print("No data fetched from the web server. Initialization aborted.")
    except Exception as e:
        print(f"Error during initialization: {e}")

# Initialize Database
def init_db():
    engine = create_engine(DATABASE_URL)
    Base.metadata.create_all(bind=engine)
    return engine


def initialize_app():
    try:
        # Initialize the database
        engine = init_db()
        Session = sessionmaker(bind=engine)
        session = Session()

        # Fetch data from the web server
        data = fetch_data_from_webserver()
        if data:
            # Insert data into the database
            save_cluster_data_to_database(session, data)
        else:
            print("No data fetched from the web server. Initialization aborted.")
    except Exception as e:
        print(f"Error during initialization: {e}")


if __name__ == "__main__":
    initialize_app()