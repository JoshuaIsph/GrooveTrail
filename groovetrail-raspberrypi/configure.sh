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

# Load existing values
CURRENT_ID=$(grep '^id:' "$CONFIG_FILE" | sed 's/id: "\(.*\)"/\1/')
CURRENT_WEBSERVER=$(grep '^webserver:' "$CONFIG_FILE" | sed 's/webserver: "\(.*\)"/\1/')
CURRENT_ROOM=$(grep '^room:' "$CONFIG_FILE" | sed 's/room: "\(.*\)"/\1/')

# ID abfragen
read -rp "Gib eine eindeutige ID ein [${CURRENT_ID}]: " NEW_ID
NEW_ID=${NEW_ID:-$CURRENT_ID}
sed -i "s/^id: .*/id: \"$NEW_ID\"/" "$CONFIG_FILE"

# Webserver-Adresse abfragen
read -rp "Webserver-Adresse [${CURRENT_WEBSERVER}]: " WEBSERVER
WEBSERVER=${WEBSERVER:-$CURRENT_WEBSERVER}

# Add http:// if missing
if [[ ! "$WEBSERVER" =~ ^https?:// ]]; then
    echo "[i] Hinweis: 'http://' wird automatisch hinzugefügt."
    WEBSERVER="http://$WEBSERVER"
fi

sed -i "s|^webserver: .*|webserver: \"$WEBSERVER\"|" "$CONFIG_FILE"

# Raumbezeichnung abfragen
read -rp "Raumbezeichnung [${CURRENT_ROOM}]: " ROOM
ROOM=${ROOM:-$CURRENT_ROOM}
sed -i "s/^room: .*/room: \"$ROOM\"/" "$CONFIG_FILE"
 # Extract values from YAML and write to .env
WEBSERVER_URL=$(grep '^webserver:' "$CONFIG_FILE" | sed 's/webserver: "\(.*\)"/\1/')
CONFIG_ID=$(grep '^id:' "$CONFIG_FILE" | sed 's/id: "\(.*\)"/\1/')
echo "WEBSERVER_URL=$WEBSERVER_URL" > .env
echo "CONFIG_ID=$CONFIG_ID" >> .env

# Ask user for LOG_TO_FILE setting
echo ""
read -rp "Log to file? Enter 1 for file, 0 for console (stdout) [0]: " LOG_TO_FILE
LOG_TO_FILE=${LOG_TO_FILE:-0}
while [[ "$LOG_TO_FILE" != "0" && "$LOG_TO_FILE" != "1" ]]; do
    read -rp "Invalid input. Enter 1 for file, 0 for console (stdout): " LOG_TO_FILE
done
echo "LOG_TO_FILE=$LOG_TO_FILE  # 0 = log to console" >> .env
echo "# 1 = log to file" >> .env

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

# Extract values from YAML and write to .env
WEBSERVER_URL=$(grep '^webserver:' "$CONFIG_FILE" | sed 's/webserver: "\(.*\)"/\1/')
CONFIG_ID=$(grep '^id:' "$CONFIG_FILE" | sed 's/id: "\(.*\)"/\1/')
echo "WEBSERVER_URL=$WEBSERVER_URL" > .env
echo "CONFIG_ID=$CONFIG_ID" >> .env
echo "[✓] .env file written with:"
echo "    WEBSERVER_URL=$WEBSERVER_URL"
echo "    CONFIG_ID=$CONFIG_ID"

echo ""
echo "[✓] Konfiguration abgeschlossen. Aktuelle Werte:"
cat "$CONFIG_FILE"
