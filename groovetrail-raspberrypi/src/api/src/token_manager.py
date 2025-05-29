import requests
import time

import logging
import sys
import os

LOG_TO_FILE = os.getenv("LOG_TO_FILE", "1") == "1"  # Standardmäßig aktiv

# Optional: stdout/stderr auf Logger umleiten – nur wenn LOG_TO_FILE aktiv
if LOG_TO_FILE:
    logging.basicConfig(
        filename="/var/log/groovetrail/groovetrail.log",
        level=logging.INFO,
        format='[api] %(asctime)s - %(levelname)s - %(message)s',
    )

    class PrintLogger:
        def __init__(self, logger):
            self.logger = logger

        def write(self, message):
            if message.strip():
                self.logger.info(message.strip())

        def flush(self):
            pass

    sys.stdout = PrintLogger(logging.getLogger())
    sys.stderr = PrintLogger(logging.getLogger())

WEBAPP_IP = os.getenv("WEBSERVER_URL","NO")

class TokenManager:
    def __init__(self):
        self.base_url =  WEBAPP_IP
        self.username = "raspi_admin"
        self.password = "passwd"
        self.token = None
        self.token_timestamp = 0
        self.token_lifetime = 300  # in Sekunden (z. B. 5 Minuten)

    def _is_token_valid(self):
        return self.token and (time.time() - self.token_timestamp < self.token_lifetime)

    def _refresh_token(self):
        try:
            response = requests.post(
                f"{self.base_url}/authentication/login",
                json={"username": self.username, "password": self.password},
                headers={"Content-Type": "application/json"},
                timeout=5
            )
            if response.status_code == 200:
                json_data = response.json()
                self.token = json_data.get("bearerToken")
                self.token_timestamp = time.time()
                print("[+] Token erfolgreich aktualisiert")
            else:
                print(f"[!] Token konnte nicht geholt werden: {response.status_code}")
                print(response.text)
                self.token = None
        except Exception as e:
            print(f"[!] Fehler beim Token holen: {e}")
            self.token = None

    def get_token(self):
        if not self._is_token_valid():
            self._refresh_token()
        return self.token

    
