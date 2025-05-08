#!/usr/bin/env bash

set -e

CONFIG_FILE="./conf/conf.yaml"

echo "[+] Lade MAC-Adressen aus: $CONFIG_FILE"

# Extract MAC addresses manually (basic YAML parsing)
MACS=()
while IFS= read -r line; do
    if [[ "$line" =~ mac:\ \"([^\"]+)\" ]]; then
        MAC="${BASH_REMATCH[1]}"
        MACS+=("$MAC")
    fi
done < "$CONFIG_FILE"

if [ ${#MACS[@]} -eq 0 ]; then
    echo "[!] Keine Lautsprecher in der Konfiguration gefunden."
    exit 1
fi

echo "[+] Gefundene Geräte:"
printf ' - %s\n' "${MACS[@]}"

# Power on Bluetooth
echo "[+] Aktiviere Bluetooth..."
bluetoothctl << EOF
power on
EOF

# Set up agent
echo "[+] Setze Agent auf NoInputNoOutput..."
bluetoothctl << EOF
agent NoInputNoOutput
default-agent
EOF

# Connect to each MAC
for DEVICE_MAC in "${MACS[@]}"; do
    echo ""
    echo "[+] Verbinde mit Gerät: $DEVICE_MAC"

    bluetoothctl << EOF
pair $DEVICE_MAC
trust $DEVICE_MAC
connect $DEVICE_MAC
EOF

    echo "[✓] Gerät $DEVICE_MAC konfiguriert."
done

echo ""
echo "[✓] Alle Lautsprecher wurden verbunden (sofern erreichbar)."
echo "[✓] Bluetooth-Verbindung abgeschlossen."