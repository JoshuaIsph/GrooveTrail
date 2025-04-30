
#!/bin/bash

set -e

echo "[+] Starting setup for Raspberry Pi dependencies..."

# Update package list
echo "[+] Updating package list..."
sudo apt-get update

# Install system dependencies
echo "[+] Installing system dependencies..."
sudo apt-get install -y python3 python3-pip sqlite3 bluez pulseaudio pulseaudio-module-bluetooth

# Install Python dependencies
echo "[+] Installing Python dependencies..."
pip3 install --upgrade pip
pip3 install -r /home/pi/g3t2/groovetrail-raspberrypi/requirements.txt

# Enable Bluetooth audio sink
echo "[+] Configuring PulseAudio for Bluetooth audio sink..."
if ! grep -q "load-module module-bluetooth-policy" /etc/pulse/default.pa; then
    echo "load-module module-bluetooth-policy" | sudo tee -a /etc/pulse/default.pa
fi
if ! grep -q "load-module module-bluetooth-discover" /etc/pulse/default.pa; then
    echo "load-module module-bluetooth-discover" | sudo tee -a /etc/pulse/default.pa
fi

# Check if PulseAudio is running
echo "[+] Checking if PulseAudio is running..."
if pulseaudio --check; then
    echo "[✓] PulseAudio is running."
else
    echo "[!] PulseAudio is not running. Starting it now..."
    pulseaudio --start
fi

# Verify PulseAudio socket
echo "[+] Verifying PulseAudio socket..."
if [ -S /run/user/1000/pulse/native ]; then
    echo "[✓] PulseAudio socket is available."
else
    echo "[!] PulseAudio socket is missing. Please check your configuration."
    exit 1
fi

# Restart services
echo "[+] Restarting Bluetooth and PulseAudio services..."
sudo systemctl restart bluetooth
pulseaudio --start

echo "[✓] Setup completed successfully!"