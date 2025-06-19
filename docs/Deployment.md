# Deployment

## 1. Docker-Container starten
   - docker-compose up --build -d

## 2. Frontend Building, Room, Raspberry und Sensorstation anlegen
 - Gehe zu http://localhost:4173/
 - Logge dich ein mit:
   - "admin" und "passwd"
   
 - Admin Dashboard öffnen
   - Create New Net
   - z.B.: TestNet
   - TestNet öffnen
   - Add Building (z.B. TestBuilding)
   - Add Member
   - add user1(Net Admin)
   - Logout

 - Logge dich ein mit:
   - "user1" und "passwd"

 - Admin Dashboard öffnen
   - TestNet öffnen
   - Add Room to Building (z.B. TestRoom)
   - Add Cluster
   - Add Raspberry to Cluster (IP-Adresse: 192.168.8.31)
   - Add Sensorstation to Raspberry (Mac-Adresse: 5a:91:34:d8:9d:41)

## 3. Arduino Sketch hochladen
 - Öffne die Arduino IDE
 - Create New Sketch
 - Copy den Code von `Sensorstation/src/main.cpp` und füge ihn in den Sketch ein
 - Verbinde den Arduino mit dem Raspberry Pi (USB)
 - Wähle den richtigen Port in der Arduino IDE aus
 - Gib die richtige Room-ID im Sketch an (z.B. 5 für TestRoom, die ID findest du im Admin Dashboard unter dem Room)
 - Lade den Sketch auf den Arduino hoch

## 4. Raspberry Pi starten
 - Verbinde den Raspberry Pi mit dem Netzwerk (z.B. WLAN)
 - Starte den Raspberry Pi
 - clone das Git Repo
 - cd g3t2/groovetrail-raspberrypi
 - gib das in die Kommandozeile ein: ./configure
 - RASPI ID findest du im Admin Dashboard unter dem Raspberry Pi
 - Wichtig: IP-Adresse der Webapp mit Port 8080 angeben
 - BLE Lautsprecher: (z.B. 04:21:44:8A:DB:EA name: Emberton)
 - ./connect.sh zum verbindungsaufbau des Lautsprechers
 - Starte Initzialisierung: docker-compose up --build -d
 - Wenn der Init fertig: ^C oder docker-compose down (erneutes starten nötig)
 - Nochmals starten: docker-compose up --build
