# Testdrehbuch – Audio Management System
**Szenario: Anmeldung, Netzwerkaufbau, Wiedergabe- und Benutzersteuerung**

---

## 1. Anmeldung
1. Die Anwendung im Browser öffnen.
2. Auf der Login-Seite das Formular für Benutzername und Passwort ausfüllen:
    - Benutzername: `admin`
    - Passwort: `passwd`
3. Auf **„Login“** klicken.
4. Nach dem Login geht’s automatisch zur Startseite
5. Hinweis: der Benutzer hat die Rolle `SYS_ADMIN`, was ihm erweiterte Rechte im System gibt

---

## 2. Neues Netzwerk anlegen
1. Zur Netzwerk-Übersicht wechseln (oben rechts Admin Dashboard)
2. Auf **„Create New Net“** klicken
3. Im Dialog:
    - Namen fürs Netzwerk eingeben (z.B. „Testnetzwerk“)
    - Standard-Playlist auswählen
4. Mit **„Create“** bestätigen
5. Das neue Netzwerk taucht jetzt in der Übersicht auf

---

## 3. Gebäude zum Netzwerk hinzufügen
1. Das Netzwerk in der Übersicht anklicken.
2. Im Abschnitt **Buildings** auf **„Add Building“** klicken.
3. Im Dialog:
    - Gebäudename eingeben (z.B. „Testgebäude“)
    - Beschreibung eintragen
    - Adresse angeben (z.B. „Musterstraße 10, 6020 Innsbruck“)
4. Auf **„Create“** klicken
5. Das Gebäude erscheint jetzt in der Gebäudeliste

---

## 4. Räume hinzufügen
1. Im geöffneten Gebäude-Bereich auf **„Rooms“** klicken
2. Auf **„Add Room“** klicken.
3. Im Dialog:
    - Raumname eingeben (z.B. „Konferenzraum 1“)
    - Optional: Beschreibung hinzufügen
4. Auf **„Create“** klicken
5. Der Raum wird in der Liste angezeigt

---

## 5. Cluster erstellen
1. Im Netzwerk auf den Bereich **Clusters** gehen.
2. Auf **„Add Cluster“** klicken.
3. Im Dialog:
    - Namen für den Cluster eingeben (z.B. „Testcluster“)
    - Playlist auswählen
4. Mit **„Create“** bestätigen.
5. Der Cluster wird in der Liste angezeigt.

---

## 6. Cluster Mergen und Splitten
1. Bei jeweiligen Cluste auf **„...“** klicken
2. Auf **„Merge Cluster“** klicken, um mehrere Cluster zu einem zusammenzuführen
3. Im Dialog:
    - Cluster auswählen, mit dem gemerged werden soll
    - auf **„Merge“** klicken
4. Auf **„Split Cluster“** klicken, um einen Cluster in mehrere aufzuteilen
5. Im Dialog:
    - Raspberry Pi auswählen, auf dem der Cluster laufen soll
    - Playlist auswählen 
    - Auf **„Split“** klicken
6. Der Cluster wird entsprechend angepasst und in der Liste angezeigt

--- 
## 7. Raspberry Pi hinzufügen
1. Bei Clusters auf **„Raspberry Pis“** klicken
2. Auf **„Add Raspberry Pi“** klicken
3. Im Dialog:
    - IP-Adresse des Raspberry Pi eingeben
4. Auf **„Create“** klicken
5. Der Raspberry Pi wird in der Liste angezeigt

---

## 8. Sensorstation hinzufügen (entweder im Buildings Tab oder Clusters Tab)
1. Bei eweiligem Raum oder Raspberri Pi auf **„Sensors“** klicken
2. Auf **„Add Sensor“** klicken.
3. Im Dialog:
    - Mac-Adresse des Sensors eingeben
    - Raspberry Pi auswählen
    - Raum auswählen
4. Auf **„Create“** klicken
5. Die Sensorstation wird in der Liste angezeigt

---

## 9. Zeitgesteuerte Wiedergabe einrichten
1. Im Net zum Bereich **Timed Playbacks** gehen
2. Auf **„Add Timed Playback“** klicken
3. Im Dialog:
    - Namen eingeben (z.B. „Morgenmusik“)
    - Startzeit festlegen (z.B. „07:00“)
    - Endzeit festlegen (z.B. „08:30“)
    - Playlist auswählen
4. Auf **„Create“** klicken.
5. Die Wiedergabe erscheint nun in der Liste

---

## 10. Nutzer zum Netzwerk hinzufügen
1. Netzwerk öffnen und zum Bereich **Members** gehen
2. Auf **„Add Member“** klicken
3. Im Dialog:
    - Nach Nutzern suchen (z.B. „user1“)
    - Nutzer auswählen
4. Auf **„+“** klicken
5. Die Nutzer tauchen jetzt in der Mitgliederliste auf

---

## 11. Mode Config
1. Im Bereich **Mode Config** auf **„Edit“** klicken
2. Folgende Einstellungen möglich:
    - **Eco-Modus** aktivieren/deaktivieren
    - **Eco-Timeout** festlegen (in Sekunden)
    - **Nachtmodus** aktivieren/deaktivieren
    - Nachtmodus-Zeiten einstellen (z.B. Start: „22:00“, Ende: „06:00“)
    - Zeitgesteuerte Wiedergaben zuweisen
3. Auf **„Save“** klicken.
4. Die neuen Einstellungen sind sofort sichtbar


---

## 12. User hinufügen
1. Im Bereich **Users** auf **„Add New User“** klicken.
2. Im Dialog:
    - Felder ausfüllen und Rolle auswählen
    - enabled Checkbox aktivieren/deaktivieren
3. Auf **„Create“** klicken.
4. Der neue Nutzer wird in der Liste angezeigt.

---

## 13. Editieren
1. Es können bei jedem hinzufügen die jeweiligen Einträge editiert bzw. gelöscht werden

---

## 14. Playlist erstellen
1. Im Bereich **Playlists** auf **„Create New Playlist“** klicken
2. Im Dialog:
    - Playlist-Namen eingeben
    - Beschreibung hinzufügen
3. Auf **„Create“** klicken
4. Die neue Playlist erscheint in der Liste

---

## 15. Playlist bearbeiten
1. In der Playlist-Liste auf **„...“** klicken
2. Auf **„Edit“** klicken
3. Im Dialog:
    - anpassen
    - State einstellen
3. Auf **„Edit Songs“** klicken
    - Songs hinzufügen/entfernen


## 16. Playlist starten
1. Auf **„Play Playlsit“** klicken
2. Im Dialog:
    - Net oder Cluster auswählen
    - auf „Start Playback“ klicken
---

## 17. Playback steuern (Skip & Stop)
1. Im jeweiligen Net oder Cluster auf **„Play“** klicken
2. Die Wiedergabe startet:
    - kann mit klick auf das **Skip-Symbol** zum nächsten Song springen
    - kann mit klick auf das **Stop-Symbol** gestoppt werden


