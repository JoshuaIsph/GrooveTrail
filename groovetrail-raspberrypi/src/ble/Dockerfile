# Use Python 3.12 slim image as the base
FROM python:3.12-slim

# Set working directory
WORKDIR /app

# Install system dependencies for Bluetooth, dbus, and bleak to work properly
RUN apt-get update && apt-get install -y \
    bluez \
    dbus \
    libglib2.0-dev \
    && rm -rf /var/lib/apt/lists/*

# Copy requirements file and install Python dependencies
COPY requirements.txt .
RUN pip install --no-cache-dir --upgrade pip && \
    pip install --no-cache-dir -r requirements.txt

# Copy your application code into the container
COPY src/ ./src

# Run your app
CMD ["python", "src/ble_manager.py"]