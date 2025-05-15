#!/usr/bin/env bash

set -e

echo "[+] Starting setup for Raspberry Pi dependencies..."

# Update package list
echo "[+] Updating package list..."
sudo apt-get update

# Install system dependencies
echo "[+] Installing system dependencies..."
sudo apt-get install -y python3 python3-pip bluez pulseaudio pulseaudio-module-bluetooth

# Install Python dependencies
echo "[+] Installing Python dependencies..."
pip3 install --upgrade pip
pip3 install -r /home/pi/g3t2/groovetrail-raspberrypi/requirements.txt

# Enable Bluetooth audio sink in PulseAudio config
echo "[+] Configuring PulseAudio for Bluetooth audio sink..."
PA_CONFIG="/etc/pulse/default.pa"

if ! grep -q "load-module module-bluetooth-policy" "$PA_CONFIG"; then
    echo "load-module module-bluetooth-policy" | sudo tee -a "$PA_CONFIG" > /dev/null
fi
if ! grep -q "load-module module-bluetooth-discover" "$PA_CONFIG"; then
    echo "load-module module-bluetooth-discover" | sudo tee -a "$PA_CONFIG" > /dev/null
fi

# Restart Bluetooth service
echo "[+] Restarting Bluetooth service..."
sudo systemctl restart bluetooth

# Start PulseAudio if not running
echo "[+] Checking if PulseAudio is running..."
if pulseaudio --check 2>/dev/null; then
    echo "[✓] PulseAudio is running."
else
    echo "[!] PulseAudio is not running. Starting it now..."
    pulseaudio --start
fi

# Wait for PulseAudio socket to become available
echo "[+] Verifying PulseAudio socket..."
for i in {1..5}; do
    if [ -S /run/user/1000/pulse/native ]; then
        echo "[✓] PulseAudio socket is available."
        break
    fi
    echo "[!] Waiting for PulseAudio socket..."
    sleep 1
done

if [ ! -S /run/user/1000/pulse/native ]; then
    echo "[✗] PulseAudio socket is still not available. Please check your configuration."
    exit 1
fi

echo "[✓] Setup completed successfully!"
