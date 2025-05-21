# GrooveTrail Raspberry Pi

This repository contains the Raspberry Pi backend for the GrooveTrail music system. It is responsible for synchronizing music playlists, managing playback, and communicating with the central web server and music player services.

---

## System Dependencies

- `bluetooth` (for device communication)
- Docker (recommended for running all services)

---

## Project Structure

```
src/
├── api/         # Exposes a FastAPI-based HTTP API for controlling playback and managing playlists.
├── ble/         # Handles Bluetooth communication and device discovery.
├── db/          # Contains database models and related logic.
├── init-db/     # Handles database initialization and synchronization with the web server.
├── playback/    # Implements the music player service for local playback.
└── scheduler/   # Manages scheduled tasks such as timed playback or status updates.
docker-compose.yml  # Orchestrates all services (API, music player, database, etc).
```

---

## Services Overview

### 1. **API Service (`src/api/`)**

- **Framework:** FastAPI
- **Responsibilities:**
    - Exposes endpoints for controlling music playback (`play`, `stop`, `next`, etc).
    - Manages playlists and song associations.
    - Handles night mode and eco mode status.
    - Syncs with the central web server for playlist and song data.
    - Communicates with the local music player service.

---

### 2. **Database Initialization Service (`src/init-db/`)**

- **Responsibilities:**
    - Initializes the local PostgreSQL database schema.
    - Fetches cluster, playlist, and timed playback data from the web server.
    - Triggers playlist fetch and synchronization via API calls.
    - Performs healthcheck sync.

---

### 3. **Music Player Service (`src/playback/`)**

- **Framework:** Flask (Python)
- **Responsibilities:**
    - Handles actual playback of music files stored locally on the Raspberry Pi.
    - Loads playlists and song file paths from the local PostgreSQL database.
    - Receives playback commands from the API service via HTTP endpoints.
    - Sends the current song title to the BLE (Bluetooth) service for display or broadcast.
    - Supports playback control features such as play, stop, next, and previous track.
    - Runs playback in a separate thread to allow responsive control (e.g., skipping tracks or stopping playback immediately).
    - Uses `mpg123` (or similar) as the backend for playing audio files.

    **Key Endpoints:**
    - `POST/GET /play/<playlist_id>`: Start playback of the specified playlist. If the playlist does not exist, attempts to play the default playlist.
    - `GET /stop`: Stop playback immediately.
    - `GET /next`: Skip to the next track in the playlist.
    - `GET /previous`: Go back to the previous track.

    **How it works:**
    - When a play request is received, the service loads the playlist from the database, starts a playback thread, and plays each song file in order.
    - The current song title is sent to the BLE service for display.
    - Playback can be stopped or skipped at any time via the corresponding endpoints.
    - If the end of the playlist is reached, playback loops to the beginning (if enabled).
    - All playback operations are thread-safe and can be controlled concurrently.

    **Dependencies:**
    - Requires `mpg123` (or another command-line audio player) to be installed in the container or on the host.
    - Communicates with the BLE service and the database.

---

### 4. **Scheduler Service (`src/scheduler/`)**

- **Framework:** Flask (Python)
- **Responsibilities:**
    - Manages scheduled playback and night mode events based on times stored in the database.
    - Provides HTTP endpoints to schedule playback or night mode for specific playlists at specific times.
    - Uses threading to trigger playback start and stop actions at the correct times.
    - Communicates with the playback service via HTTP requests to control music playback.

    **Key Endpoints:**
    - `POST /schedule/timed-playback/<playback_id>`: Schedule a timed playback event using the start and end times from the database for the given playback ID.
    - `POST /schedule/nightmode/<nightmode_id>`: Schedule a night mode playback event using the start and end times from the database for the given nightmode ID.

    **How it works:**
    - When a scheduling endpoint is called, the service fetches the relevant start and end times and playlist ID from the database.
    - It then uses Python’s `threading.Timer` to trigger playback start and stop at the scheduled times by sending HTTP requests to the playback service.
    - This allows for automated music playback or night mode activation/deactivation without manual intervention.

    **Dependencies:**
    - Requires access to the same PostgreSQL database as the other services.
    - Needs the playback service to be running and accessible via HTTP.

---

## API Endpoints

Below are the main endpoints exposed by the API service (`src/api/src/api_manager.py`):

### Playback Control

| Endpoint                | Method | Description                                |
|-------------------------|--------|--------------------------------------------|
| `/health`               | GET    | Health check                               |
| `/play/{playlist_id}`   | GET    | Start playback for a playlist              |
| `/stop`                 | GET    | Stop playback                              |
| `/next`                 | GET    | Skip to next track                         |
| `/reload/{playlist_id}` | GET    | Reload playlist from disk                  |

### Playlist Management

| Endpoint                                         | Method | Description                                 |
|--------------------------------------------------|--------|---------------------------------------------|
| `/playlist/{playlist_id}/start`                  | POST   | Start a playlist                            |
| `/playlist/{playlist_id}/delete`                 | DELETE | Delete a playlist and orphaned songs        |
| `/playlist/{playlist_id}/addSong/{song_id}`      | POST   | Add a song to a playlist                    |
| `/playlist/{playlist_id}/deleteSong/{song_id}`   | DELETE | Remove a song from a playlist               |
| `/fetch-playlist/{playlist_id}`                  | GET    | Fetch and save a playlist from the webserver|

### Night Mode & Eco Mode

| Endpoint                        | Method | Description                                 |
|---------------------------------|--------|---------------------------------------------|
| `/status-nightmode`             | PUT    | Update night mode status for a room         |
| `/toggle-night-mode`            | GET    | Toggle night mode for a room                |
| `/nightmode-status-info/{room}` | GET    | Get night mode status for a room            |
| `/nightmode-time-info/{room}`   | GET    | Get night mode time info for a room         |
| `/nightmode-times`              | PUT    | Update night mode times for a room          |
| `/status-ecomode`               | PUT    | Update eco mode status                      |
| `/ecomode-info`                 | GET    | Get eco mode status                         |

### Synchronization

| Endpoint         | Method | Description                                 |
|------------------|--------|---------------------------------------------|
| `/sync`          | GET    | Sync cluster and playlist data from webapp  |

---

## Communication Flow

- **Startup:**  
    The `init-db` service fetches cluster and playlist data from the web server and triggers playlist synchronization by calling the API service's `/fetch-playlist/{playlist_id}` endpoint.

- **Playlist Sync:**  
    The API service fetches playlist and song metadata from the web server, downloads MP3 files, and updates the local database.

- **Playback Control:**  
    The API service receives HTTP requests (from the web server or local UI) and forwards playback commands to the music player service.

- **Status Updates:**  
    Night mode and eco mode statuses are managed via API endpoints and stored in the local database. These can be synchronized with the web server as needed.

---

## Usage

1. **Install dependencies** (./setup.sh).
2. **Configure environment variables** (./configure.sh).
3. **Start all services** using Docker Compose(docker-compose up --build)

---

## Notes

- All playlist and song data is synchronized from the central web server.
- MP3 files are stored locally in `/app/music`.
- For development and debugging, you can use the mock server response in `init.py`.
- Make sure the web server and music player services are reachable from the Raspberry Pi.

---

## Contributors

- [Your Team Names Here]

---

For further details, see the code in [`src/api/src/api_manager.py`](src/api/src/api_manager.py) and [`src/init-db/init.py`](src/init-db/init.py).