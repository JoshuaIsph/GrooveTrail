import os
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker, declarative_base

import logging
import sys

LOG_TO_FILE = os.getenv("LOG_TO_FILE", "1") == "1"  # Standardmäßig aktiv

# Optional: stdout/stderr auf Logger umleiten – nur wenn LOG_TO_FILE aktiv
if LOG_TO_FILE:
    logging.basicConfig(
        filename="/var/log/groovetrail/groovetrail.log",
        level=logging.INFO,
        format='[postgres_db] %(asctime)s - %(levelname)s - %(message)s',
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

# Get the database URL from environment variables
DATABASE_URL = os.getenv("DATABASE_URL", "postgresql://groovetrail:securepassword@groovetrail-postgres:5432/groovetrail_db")

engine = create_engine(DATABASE_URL)
SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)
Base = declarative_base()

def init_db():
    """Create database tables if they don't exist."""
    from db import models  # Import models before table creation
    print("Initializing database...")
    try:
        Base.metadata.create_all(bind=engine)
        print("Database tables created.")
    except Exception as e:
        print(f"Error creating tables: {e}")


if __name__ == "__main__":
    print ("main called")
    print(f"Connecting to database at {DATABASE_URL}")
    init_db()
