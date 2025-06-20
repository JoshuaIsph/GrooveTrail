import requests
import time
import logging
import sys
import os

# Check if logging to file is enabled via environment variable
LOG_TO_FILE = os.getenv("LOG_TO_FILE", "1") == "1"  # Enabled by default

# Configure logging to file if LOG_TO_FILE is enabled
if LOG_TO_FILE:
    logging.basicConfig(
        filename="/var/log/groovetrail/groovetrail.log",  # Log file path
        level=logging.INFO,  # Log level
        format='[api] %(asctime)s - %(levelname)s - %(message)s',  # Log message format
    )

    class PrintLogger:
        """
        Redirects stdout and stderr to the logger.
        """

        def __init__(self, logger):
            """
            Initialize the PrintLogger with a logger instance.

            Args:
                logger (logging.Logger): Logger instance to write messages to.
            """
            self.logger = logger

        def write(self, message):
            """
            Write a message to the logger if it is not empty.

            Args:
                message (str): The message to log.
            """
            if message.strip():
                self.logger.info(message.strip())

        def flush(self):
            """
            Flush method for compatibility with file-like interfaces.
            """
            pass

    # Redirect stdout and stderr to the logger
    sys.stdout = PrintLogger(logging.getLogger())
    sys.stderr = PrintLogger(logging.getLogger())

# Get the web application IP address from environment variables
WEBAPP_IP = os.getenv("WEBSERVER_URL", "NO")  # Default to "NO" if not set

class TokenManager:
    """
    Manages authentication tokens for accessing the web application.

    Attributes:
        base_url (str): The base URL of the web application.
        username (str): The username for authentication.
        password (str): The password for authentication.
        token (str): The current authentication token.
        token_timestamp (float): The timestamp when the token was last updated.
        token_lifetime (int): The lifetime of the token in seconds.
    """

    def __init__(self):
        """
        Initializes the TokenManager with default values.
        """
        self.base_url = WEBAPP_IP
        self.username = "raspi_admin"
        self.password = "passwd"
        self.token = None
        self.token_timestamp = 0
        self.token_lifetime = 300  # Token lifetime in seconds (e.g., 5 minutes)

    def _is_token_valid(self):
        """
        Checks if the current token is valid based on its lifetime.

        Returns:
            bool: True if the token is valid, False otherwise.
        """
        return self.token and (time.time() - self.token_timestamp < self.token_lifetime)

    def _refresh_token(self):
        """
        Refreshes the authentication token by making a request to the web application.

        If the request is successful, updates the token and its timestamp.
        If the request fails, logs the error and sets the token to None.
        """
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
                print("[+] Token successfully refreshed")
            else:
                print(f"[!] Failed to fetch token: {response.status_code}")
                print(response.text)
                self.token = None
        except Exception as e:
            print(f"[!] Error while fetching token: {e}")
            self.token = None

    def get_token(self):
        """
        Retrieves the current authentication token.

        If the token is invalid or expired, refreshes it before returning.

        Returns:
            str: The current authentication token, or None if it could not be refreshed.
        """
        if not self._is_token_valid():
            self._refresh_token()
        return self.token