from sqlalchemy import create_engine
from models import Base
import os
import time

# Retry-Logik, weil Postgres evtl. noch nicht bereit ist
url = os.environ["DATABASE_URL"]

for i in range(10):
    try:
        engine = create_engine(url)
        Base.metadata.create_all(bind=engine)
        print("Database initialized.")
        break
    except Exception as e:
        print(f"Waiting for db... ({i+1}/10)")
        time.sleep(2)
else:
    print("Failed to initialize database.")
