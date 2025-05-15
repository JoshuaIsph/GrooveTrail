#include <ArduinoBLE.h>
#include "rgb_lcd.h" // Grove LCD library

#define MOTION_PIN 7  // PIR-Sensor an Pin 7
#define BUTTON_PLAY 2
#define BUTTON_STOP 3
#define BUTTON_SKIP 4
#define BUTTON_MODI 5
#define BUTTON_NIGHTMODE 6

#define ROOM_ID "000000000001"
String serviceUUID_prefix = "12345678-1234-5678-1234-"; 
String motionUUID_prefix = "87654321-4321-8765-4321-";
String buttonUUID_prefix = "43218765-8765-4321-8765-";
String songTitleUUID_prefix = "12345678-1234-5678-abcd-";
String infoUUID_prefix = "abcdef01-2345-6789-abcd-";


String bleUUID = serviceUUID_prefix + String(ROOM_ID);
String motionUUID = motionUUID_prefix + String(ROOM_ID);
String buttonUUID = buttonUUID_prefix + String(ROOM_ID);
String songTitleUUID = songTitleUUID_prefix + String(ROOM_ID);
String infoUUID = infoUUID_prefix + String(ROOM_ID);

BLEService bleService(bleUUID.c_str()); // Eindeutige UUID
BLEByteCharacteristic motionCharacteristic(motionUUID.c_str(), BLERead | BLENotify);
BLEByteCharacteristic buttonCharacteristic(buttonUUID.c_str(), BLERead | BLENotify);
BLECharacteristic songTitleCharacteristic(songTitleUUID.c_str(), BLEWrite, 50);
BLECharacteristic infoCharacteristic(infoUUID.c_str(), BLEWrite | BLERead, 50); 

int lastMotionState = LOW; // Speichert den letzten Zustand des PIR-Sensors
String currentSongTitle = ""; // Variable zum Speichern des aktuellen Songtitels
String currentInfoMessage = ""; // Variable zum Speichern der aktuellen Nachricht
rgb_lcd lcd;
unsigned long lastButtonPressTime = 0;
bool waitingForResponse = false;


void setup() {
    Serial.begin(9600);
    while (!Serial);

    pinMode(MOTION_PIN, INPUT);
    pinMode(BUTTON_PLAY, INPUT_PULLUP);
    pinMode(BUTTON_STOP, INPUT_PULLUP);
    pinMode(BUTTON_SKIP, INPUT_PULLUP);
    pinMode(BUTTON_MODI, INPUT_PULLUP);
    pinMode(BUTTON_NIGHTMODE, INPUT_PULLUP);

    lcd.begin(16, 2);
    lcd.setCursor(0, 0);
    delay(2000);
    lcd.clear();

    // BLE starten
    if (!BLE.begin()) {
        Serial.println("BLE-Fehler!");
        while (1);
    }

    BLE.setLocalName("GrooveTrailSensor");
    BLE.setAdvertisedService(bleService);

    bleService.addCharacteristic(motionCharacteristic);
    bleService.addCharacteristic(buttonCharacteristic);
    bleService.addCharacteristic(songTitleCharacteristic);
    bleService.addCharacteristic(infoCharacteristic);
    BLE.addService(bleService);

    startBLE();
}

void loop() {
    BLEDevice central = BLE.central(); // Prüft, ob ein Raspberry Pi verbunden ist

    if (central) {
        Serial.println("Raspberry Pi verbunden!");

        while (central.connected()) {
            // Prüfe auf neuen Songtitel
            if (songTitleCharacteristic.written()) {
                char songTitle[51]; // Puffer für den Songtitel (50 Zeichen + Nullterminator)
                int len = songTitleCharacteristic.readValue((uint8_t*)songTitle, 50);
                songTitle[len] = '\0'; // Nullterminator hinzufügen

                currentSongTitle = String(songTitle); // In String umwandeln

                lcd.setCursor(0, 0);
                String displayText = currentSongTitle.substring(0, 16);
                while (displayText.length() < 16) displayText += " "; // Mit Leerzeichen auffüllen
                lcd.print(displayText);

                waitingForResponse = false; // Empfang erfolgt -> kein Fehler
            }

            // Prüfe, ob eine Nachricht an die INFO_UUID gesendet wurde
            if (infoCharacteristic.written()) {
                char infoMessage[51]; // Puffer für die Nachricht (50 Zeichen + Nullterminator)
                int len = infoCharacteristic.readValue((uint8_t*)infoMessage, 50);
                infoMessage[len] = '\0'; // Nullterminator hinzufügen

                currentInfoMessage = String(infoMessage); // In String umwandeln

                lcd.setCursor(0, 1);  // Zeile 2, Position 0
                String displayMessage = currentInfoMessage.substring(0, 16); // Zeige nur 16 Zeichen
                while (displayMessage.length() < 16) displayMessage += " "; // Mit Leerzeichen auffüllen
                lcd.print(displayMessage);  // Nachricht anzeigen

                waitingForResponse = false; // Empfang erfolgt -> kein Fehler
            }

            // PIR-Sensor Status nur bei Änderung senden
            int motionState = digitalRead(MOTION_PIN);
            if (motionState != lastMotionState) {
                motionCharacteristic.writeValue(motionState);
                Serial.print("Bewegung: ");
                Serial.println(motionState);
                lastMotionState = motionState;
            }

            // Button-Status prüfen und senden
            if (digitalRead(BUTTON_PLAY) == LOW) {
                buttonCharacteristic.writeValue(1);
                Serial.println("Play gedrückt");
                lastButtonPressTime = millis();
                waitingForResponse = true;
                delay(1000); // Debounce-Time
            }
            if (digitalRead(BUTTON_STOP) == LOW) {
                buttonCharacteristic.writeValue(2);
                Serial.println("Stop gedrückt");
                lastButtonPressTime = millis();
                waitingForResponse = true;
                delay(1000);
            }
            if (digitalRead(BUTTON_SKIP) == LOW) {
                buttonCharacteristic.writeValue(3);
                Serial.println("Skip gedrückt");
                lastButtonPressTime = millis();
                waitingForResponse = true;
                delay(1000);
            }
            if (digitalRead(BUTTON_MODI) == LOW) {
                buttonCharacteristic.writeValue(4);
                Serial.println("Info gedrückt");
                lastButtonPressTime = millis();
                waitingForResponse = true;
                delay(1000);
            }
            if (digitalRead(BUTTON_NIGHTMODE) == LOW) {
                buttonCharacteristic.writeValue(5);
                Serial.println("Toggle Nightmode gedrückt");
                lastButtonPressTime = millis();
                waitingForResponse = true;
                delay(1000);
            }
            // Wenn nach Button-Druck keine Reaktion kommt
            if (waitingForResponse && millis() - lastButtonPressTime > 15000) {
                lcd.setCursor(0, 0);
                lcd.print("error: no conn  ");

                lcd.setCursor(0, 1);
                lcd.print("reconnecting....    ");
                waitingForResponse = false; // Fehler wurde bereits gemeldet
                startBLE();
            }
            delay(100);
        }

        Serial.println("Raspberry Pi getrennt!");
        lcd.setCursor(0, 0);
        lcd.print("connection lost");
        lcd.setCursor(0, 1);
        lcd.clear();
    }
}

void startBLE(){
  BLE.advertise();
  Serial.println("BLE gestartet, warte auf Verbindung...");
  lcd.setCursor(0, 0);
  lcd.print("start BLE,     ");
  lcd.setCursor(0, 1);
  lcd.print("wait for connection    ");
}
