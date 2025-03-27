#!/bin/bash

echo "[+] Starting DBus..."
service dbus start
dbus-daemon --system


echo "[+] Starting bluetoothd..."
bluetoothd &

# Optional: Small delay to let the services initialize
sleep 2

echo "[+] Running playback manager..."
python playback_manager.py
