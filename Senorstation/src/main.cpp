#include <ArduinoBLE.h>

#define MOTION_PIN 7  // PIR-Sensor an Pin 7
#define BUTTON_PLAY 2
#define BUTTON_STOP 3
#define BUTTON_SKIP 4
#define BUTTON_PLACEHOLDER1 5
#define BUTTON_PLACEHOLDER2 6

BLEService motionService("12345678-1234-5678-1234-56789abcdef0"); // Eindeutige UUID
BLEByteCharacteristic motionCharacteristic("87654321-4321-8765-4321-abcdef123456", BLERead | BLENotify);
BLEByteCharacteristic buttonCharacteristic("43218765-8765-4321-8765-abcdef654321", BLERead | BLENotify);

int lastMotionState = LOW; // Speichert den letzten Zustand des PIR-Sensors

void setup() {
    Serial.begin(9600);
    while (!Serial);

    pinMode(MOTION_PIN, INPUT);
    pinMode(BUTTON_PLAY, INPUT_PULLUP);
    pinMode(BUTTON_STOP, INPUT_PULLUP);
    pinMode(BUTTON_SKIP, INPUT_PULLUP);
    pinMode(BUTTON_PLACEHOLDER1, INPUT_PULLUP);
    pinMode(BUTTON_PLACEHOLDER2, INPUT_PULLUP);

    // BLE starten
    if (!BLE.begin()) {
        Serial.println("BLE-Fehler!");
        while (1);
    }

    BLE.setLocalName("GrooveTrailSensor");
    BLE.setAdvertisedService(motionService);

    motionService.addCharacteristic(motionCharacteristic);
    motionService.addCharacteristic(buttonCharacteristic);
    BLE.addService(motionService);

    BLE.advertise();
    Serial.println("BLE gestartet, warte auf Verbindung...");
}

void loop() {
    BLEDevice central = BLE.central(); // Prüft, ob ein Raspberry Pi verbunden ist

    if (central) {
        Serial.println("Raspberry Pi verbunden!");

        while (central.connected()) {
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
            }
            if (digitalRead(BUTTON_STOP) == LOW) {
                buttonCharacteristic.writeValue(2);
                Serial.println("Stop gedrückt");
            }
            if (digitalRead(BUTTON_SKIP) == LOW) {
                buttonCharacteristic.writeValue(3);
                Serial.println("Skip gedrückt");
            }
            if (digitalRead(BUTTON_PLACEHOLDER1) == LOW) {
                buttonCharacteristic.writeValue(4);
                Serial.println("Platzhalter1 gedrückt");
            }
            if (digitalRead(BUTTON_PLACEHOLDER2) == LOW) {
                buttonCharacteristic.writeValue(5);
                Serial.println("Platzhalter2 gedrückt");
            }

            delay(100);
        }

        Serial.println("Raspberry Pi getrennt!");
    }
}
