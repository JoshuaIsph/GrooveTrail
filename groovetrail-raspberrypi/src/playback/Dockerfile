FROM python:3.12-slim

WORKDIR /app

# Installiere mpv (für das Playback) und bluetoothctl
RUN apt-get update && apt-get install -y mpv pulseaudio bluez bluetooth && rm -rf /var/lib/apt/lists/*

COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY src/ ./src

CMD ["python", "src/playback_manager.py"]
