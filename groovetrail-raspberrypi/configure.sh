#!/bin/bash

set -e

CONFIG_FILE="./conf/conf.yaml"

# Check if the YAML file exists, create it if not
if [ ! -f "$CONFIG_FILE" ]; then
    echo "[+] Erzeuge neue $CONFIG_FILE..."
    echo -e "webserver: \"\"\nroom: \"\"\nid: \"\"\nspeakers: []" > "$CONFIG_FILE"
else
    echo "[!] Warnung: $CONFIG_FILE existiert bereits. Änderungen werden übernommen."
fi

# ID abfragen
read -rp "Gib eine eindeutige ID ein: " NEW_ID
sed -i "s/^id: .*/id: \"$NEW_ID\"/" "$CONFIG_FILE"

# Webserver-Adresse abfragen
read -rp "Webserver-Adresse: " WEBSERVER
sed -i "s/^webserver: .*/webserver: \"$WEBSERVER\"/" "$CONFIG_FILE"

# Raumbezeichnung abfragen
read -rp "Raumbezeichnung: " ROOM
sed -i "s/^room: .*/room: \"$ROOM\"/" "$CONFIG_FILE"

# Alte Speaker-Liste löschen
sed -i "/^speakers:/,/^$/d" "$CONFIG_FILE"
echo "speakers:" >> "$CONFIG_FILE"

# Ensure the speakers key exists
if ! grep -q "^speakers:" "$CONFIG_FILE"; then
    echo -e "\nspeakers:" >> "$CONFIG_FILE"
fi

# Manuelle MAC-Adressen und Namen hinzufügen
echo ""
read -rp "Möchtest du MAC-Adressen und zugehörige Namen manuell hinzufügen? (y/n): " ADD_MANUAL
if [[ "$ADD_MANUAL" == "y" || "$ADD_MANUAL" == "Y" ]]; then
    while true; do
        read -rp "MAC-Adresse eingeben (oder leer lassen zum Beenden): " MAC
        if [ -z "$MAC" ]; then
            break
        fi
        # Validate MAC address format
        if [[ ! "$MAC" =~ ^([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}$ ]]; then
            echo "[!] Ungültige MAC-Adresse. Bitte erneut eingeben."
            continue
        fi
        read -rp "Name des Lautsprechers eingeben: " SPEAKER_NAME
        # Append the MAC address and speaker name as a key-value pair
        sed -i "/^speakers:/a\  - mac: \"$MAC\"\n    name: \"$SPEAKER_NAME\"" "$CONFIG_FILE"
    done
fi

echo ""
echo "[✓] Konfiguration abgeschlossen. Aktuelle Werte:"
cat "$CONFIG_FILE"