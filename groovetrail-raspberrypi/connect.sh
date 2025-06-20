#!/usr/bin/env bash

set -euo pipefail

CONFIG_FILE="./conf/conf.yaml"

# Prüfen, ob das Script mit Root-Rechten läuft
if [ "$EUID" -ne 0 ]; then
    echo "[!] Bitte das Skript als root oder mit sudo ausführen."
    exit 1
fi

echo "[+] Lade MAC-Adressen aus: $CONFIG_FILE"

MACS=()
# Manuelles Parsen: Zeilen mit mac: "..."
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

# Bluetooth einschalten
echo "[+] Aktiviere Bluetooth..."
bluetoothctl << EOF
power on
EOF
sleep 2

# Agent setzen
echo "[+] Setze Agent auf NoInputNoOutput..."
bluetoothctl << EOF
agent NoInputNoOutput
default-agent
EOF
sleep 2

# Bluetooth-Scan kurz aktivieren, um Geräte sichtbar zu machen
echo "[+] Starte Bluetooth-Scan..."
bluetoothctl << EOF
scan on
EOF
sleep 5
bluetoothctl << EOF
scan off
EOF
sleep 2

# Verbindung zu jedem Gerät herstellen
for DEVICE_MAC in "${MACS[@]}"; do
    echo ""
    echo "[+] Verbinde mit Gerät: $DEVICE_MAC"

    # Paaren versuchen
    if bluetoothctl pair "$DEVICE_MAC"; then
        echo "[✓] Paarung erfolgreich: $DEVICE_MAC"
    else
        echo "[!] Paarung fehlgeschlagen oder Gerät schon gekoppelt: $DEVICE_MAC"
    fi

    # Vertrauen setzen
    bluetoothctl trust "$DEVICE_MAC"

    # Verbinden und Erfolg prüfen
    if bluetoothctl connect "$DEVICE_MAC" | grep -q -E "Connection successful|Verbunden"; then
        echo "[✓] Verbindung erfolgreich: $DEVICE_MAC"
    else
        echo "[✗] Fehler beim Verbinden: $DEVICE_MAC"
    fi

    sleep 2
done

echo ""
echo "[✓] Alle Lautsprecher wurden verbunden (sofern erreichbar)."
echo "[✓] Bluetooth-Verbindung abgeschlossen."