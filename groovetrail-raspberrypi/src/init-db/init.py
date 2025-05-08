import yaml
import os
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

# Load configuration from conf.yml
def load_config():
    # Get the path to the conf.yml file located in /app/conf/
    config_path = os.path.join(os.path.dirname(__file__), 'conf', 'conf.yaml')


    with open(config_path, 'r') as f:
        return yaml.safe_load(f)
    
# Insert all speakers from the YAML configuration into the database
def load_speakers_config(session, config):
    # Get the list of speakers from the YAML
    speakers = config.get("speakers", [])

    if not speakers:
        print("[!] No speakers found in the configuration.")
        return

    for speaker_data in speakers:
        mac_address = speaker_data.get("mac", "")
        name = speaker_data.get("name", "")

        if not mac_address or not name:
            print("[!] Skipping invalid speaker entry (missing MAC or name).")
            continue

        # Check if a speaker with the same MAC address already exists
        existing_speaker = session.query(Speaker).filter_by(bluetooth_mac_address=mac_address).first()

        if existing_speaker:
            print(f"[!] Speaker '{name}' with MAC '{mac_address}' already exists in the database.")
            continue

        # Create a new Speaker entry
        speaker = Speaker(
            name=name,
            room_id=None,  # Room association can be updated later
            bluetooth_mac_address=mac_address,
        )

        session.add(speaker)
        print(f"[+] Added speaker '{name}' with MAC '{mac_address}' to the database.")

    session.commit()
    print("[✓] All speakers from the configuration have been loaded into the database.")



# Initialize Database
def init_db():
    # Database URL from environment variable (replace with your actual DB URL)
    database_url = os.getenv("DATABASE_URL", "postgresql://username:password@localhost/dbname")
    engine = create_engine(database_url)
    Base.metadata.create_all(bind=engine)
    return engine



# Add mock data to the databasedel
def populate_mock_data(session):
    # --- Cluster ---
    cluster = Cluster(name="Main Cluster")
    session.add(cluster)

    # --- Rooms ---
    room1 = Room(name="Living Room", cluster=cluster)
    room2 = Room(name="Bedroom", cluster=cluster)
    session.add_all([room1, room2])

    # --- Songs ---
    song1 = Song(title="Song A", artist="Artist X", duration_seconds=210)
    song2 = Song(title="Song B", artist="Artist Y", duration_seconds=180)
    song3 = Song(title="Song C", artist="Artist Z", duration_seconds=240)
    session.add_all([song1, song2, song3])

    # --- Playlist ---
    playlist = Playlist(name="Morning Playlist", songs=[song1, song2])
    session.add(playlist)

    # --- TimedPlayback ---
    timed_playback = TimedPlayback(
        start_time="07:00",
        end_time="08:00",
        room=room1,
        playlist=playlist
    )
    session.add(timed_playback)

    # --- NightMode ---
    night_mode = NightMode(
        start_time="22:00",
        end_time="06:00",
        status=True,
        room=room2
    )
    session.add(night_mode)

    # --- EcoMode ---
    eco_mode = EcoMode(status=True)
    session.add(eco_mode)

    # --- DefaultMode ---
    default_mode = DefaultMode(status=True)
    session.add(default_mode)

    # --- Speakers ---
    speaker = Speaker(
        name="Mock Speaker",
        bluetooth_mac_address="00:11:22:33:44:55",
        room=room1
    )
    session.add(speaker)

    # --- SensorStation ---
    sensor_station = SensorStation(
        sensor_type="Temperature",
        status=True,
        room=room1,
        speaker=speaker
    )
    session.add(sensor_station)

    session.commit()
    print("Mock data successfully inserted into the database.")


# Main Initialization Function
def initialize_app():
    # Load the configuration
    config = load_config()

    # Initialize the database
    engine = init_db()
    Session = sessionmaker(bind=engine)
    session = Session()

    # Load Bluetooth configuration into the database
    load_speakers_config(session, config)

    # Populate with mock data 
    #Can be commented out not to load new on container restart !!!!!!
    populate_mock_data(session)



if __name__ == "__main__":
    initialize_app()
