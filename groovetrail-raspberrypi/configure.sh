#!/usr/bin/env bash

set -e

CONFIG_FILE="./conf/conf.yaml"

# Create config directory if needed
mkdir -p "$(dirname "$CONFIG_FILE")"

# Check if the YAML file exists, create it if not
if [ ! -f "$CONFIG_FILE" ]; then
    echo "[+] Erzeuge neue $CONFIG_FILE..."
    echo -e "webserver: \"\"\nroom: \"\"\nid: \"\"\nspeakers: []" > "$CONFIG_FILE"
else
    echo "[!] Warnung: $CONFIG_FILE existiert bereits. Änderungen werden übernommen."
fi

# ID abfragen
while true; do
    read -rp "Gib eine eindeutige ID ein: " NEW_ID
    [ -n "$NEW_ID" ] && break
    echo "[!] ID darf nicht leer sein."
done
sed -i "s/^id: .*/id: \"$NEW_ID\"/" "$CONFIG_FILE"

# Webserver-Adresse abfragen
while true; do
    read -rp "Webserver-Adresse: " WEBSERVER
    [ -n "$WEBSERVER" ] && break
    echo "[!] Webserver-Adresse darf nicht leer sein."
done
sed -i "s/^webserver: .*/webserver: \"$WEBSERVER\"/" "$CONFIG_FILE"

# Raumbezeichnung abfragen
while true; do
    read -rp "Raumbezeichnung: " ROOM
    [ -n "$ROOM" ] && break
    echo "[!] Raumbezeichnung darf nicht leer sein."
done
sed -i "s/^room: .*/room: \"$ROOM\"/" "$CONFIG_FILE"

# Remove old speakers block if it exists
sed -i '/^speakers:/,/^ *[^- ]/d' "$CONFIG_FILE"

# Add speakers key
echo -e "speakers:" >> "$CONFIG_FILE"

# Manuelle MAC-Adressen und Namen hinzufügen
echo ""
read -rp "Möchtest du MAC-Adressen und zugehörige Namen manuell hinzufügen? (y/n): " ADD_MANUAL
if [[ "$ADD_MANUAL" =~ ^[Yy]$ ]]; then
    while true; do
        read -rp "MAC-Adresse eingeben (oder leer lassen zum Beenden): " MAC
        if [ -z "$MAC" ]; then
            break
        fi
        if [[ ! "$MAC" =~ ^([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}$ ]]; then
            echo "[!] Ungültige MAC-Adresse. Bitte erneut eingeben."
            continue
        fi
        read -rp "Name des Lautsprechers eingeben: " SPEAKER_NAME
        if [ -z "$SPEAKER_NAME" ]; then
            echo "[!] Name darf nicht leer sein."
            continue
        fi
        echo -e "  - mac: \"$MAC\"\n    name: \"$SPEAKER_NAME\"" >> "$CONFIG_FILE"
    done
fi
# Extract webserver from YAML and write to .env
WEBSERVER_URL=$(grep '^webserver:' "$CONFIG_FILE" | sed 's/webserver: "\(.*\)"/\1/')
echo "WEBSERVER_URL=$WEBSERVER_URL" > .env
echo "[✓] .env file written with WEBSERVER_URL=$WEBSERVER_URL"

echo ""
echo "[✓] Konfiguration abgeschlossen. Aktuelle Werte:"
cat "$CONFIG_FILE"

