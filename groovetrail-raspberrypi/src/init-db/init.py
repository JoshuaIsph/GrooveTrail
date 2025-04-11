import yaml
import os
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker
from models import Base, Speaker 

# Load configuration from conf.yml
def load_config():
    # Get the path to the conf.yml file located in /app/conf/
    config_path = os.path.join(os.path.dirname(__file__), 'conf', 'conf.yml')


    with open(config_path, 'r') as f:
        return yaml.safe_load(f)

# Initialize Database
def init_db():
    # Database URL from environment variable (replace with your actual DB URL)
    database_url = os.getenv("DATABASE_URL", "postgresql://username:password@localhost/dbname")
    engine = create_engine(database_url)
    Base.metadata.create_all(bind=engine)
    return engine

# Insert Bluetooth configuration into the database (with room association set to NULL)
def load_bluetooth_config(session, config):
    # Get Bluetooth information from the YAML
    bluetooth_device_name = config.get("bluetooth", {}).get("device_name", "")
    bluetooth_mac_address = config.get("bluetooth", {}).get("mac_address", "")

    # Create or update Bluetooth configuration in the Speaker table without room association
    speaker = Speaker(
        name=bluetooth_device_name,  # Assuming `device_name` goes into the `name` field of Speaker
        
        room_id=None,  # Set the room_id to NULL as requested
    )
    
    speaker.bluetooth_mac_address = bluetooth_mac_address  # Assuming you've added this field to the Speaker class

    session.add(speaker)
    session.commit()
    print(f"Bluetooth configuration for device '{bluetooth_device_name}' loaded into the database.")

# Main Initialization Function
def initialize_app():
    # Load the configuration
    config = load_config()

    # Initialize the database
    engine = init_db()
    Session = sessionmaker(bind=engine)
    session = Session()

    # Load Bluetooth configuration into the database
    load_bluetooth_config(session, config)

if __name__ == "__main__":
    initialize_app()
