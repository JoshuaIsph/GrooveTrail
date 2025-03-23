#!/bin/bash

# Replace this with your speaker's MAC address
DEVICE_MAC="2C:FD:B4:95:14:D3"

echo "[+] Starting Bluetooth setup for device: $DEVICE_MAC"

# Turn on Bluetooth if it's off
echo "[+] Powering on Bluetooth..."
bluetoothctl << EOF
power on
EOF

# Make sure the agent is on (to handle pairing)
echo "[+] Setting agent to NoInputNoOutput..."
bluetoothctl << EOF
agent NoInputNoOutput
default-agent
EOF

# Pair with the device
echo "[+] Pairing with the device..."
bluetoothctl << EOF
pair $DEVICE_MAC
EOF

# Trust the device so it auto-connects in the future
echo "[+] Trusting the device..."
bluetoothctl << EOF
trust $DEVICE_MAC
EOF

# Connect to the device
echo "[+] Connecting to the device..."
bluetoothctl << EOF
connect $DEVICE_MAC
EOF

echo "[+] Bluetooth setup complete!"
