#include <ArduinoBLE.h>

#define MOTION_PIN 7  // PIR-Sensor an Pin 7

BLEService motionService("12345678-1234-5678-1234-56789abcdef0"); // Eine eindeutige UUID
BLEByteCharacteristic motionCharacteristic("87654321-4321-8765-4321-abcdef123456",  // UUID der Charakteristik
                                            BLERead | BLENotify); // Lese- und Notify-Berechtigungen

void setup() {
    Serial.begin(9600);
    while (!Serial);

    pinMode(MOTION_PIN, INPUT);
    
    // BLE starten
    if (!BLE.begin()) {
        Serial.println("BLE-Fehler!");
        while (1);
    }

    BLE.setLocalName("GrooveTrailSensor");
    BLE.setAdvertisedService(motionService);

    motionService.addCharacteristic(motionCharacteristic);
    BLE.addService(motionService);

    BLE.advertise();
    Serial.println("BLE gestartet, warte auf Verbindung...");
}

void loop() {
    BLEDevice central = BLE.central(); // Prüft, ob ein Raspberry Pi verbunden ist

    if (central) {
        Serial.println("Raspberry Pi verbunden!");

        while (central.connected()) {
            int motionState = digitalRead(MOTION_PIN);
            motionCharacteristic.writeValue(motionState);  // Sendet 1 oder 0 per BLE
            Serial.println(motionState);
            delay(500); // Verhindert zu häufige Übertragungen
        }

        Serial.println("Raspberry Pi getrennt!");
    }
}