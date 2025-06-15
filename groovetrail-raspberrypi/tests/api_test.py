import unittest
import pytest
from fastapi.testclient import TestClient
from unittest.mock import patch, mock_open, MagicMock
import sys
import os

# Setup path to import your app
sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), '../src/api/src')))

with patch("logging.FileHandler"):
    from api_manager import app
    client = TestClient(app)


# -----------------------------
# unittest.TestCase based tests
# -----------------------------
class APITestSuite(unittest.TestCase):

    def test_health(self):
        response = client.get("/health")
        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.json(), {"status": "ok"})

    def test_root(self):
        with patch("api_manager.WEBAPP_URL", "http://localhost/"):
            response = client.get("/")
            self.assertEqual(response.status_code, 200)
            self.assertIn("root", response.json()["message"])

    def test_logs_not_found(self):
        with patch("api_manager.os.path.exists", return_value=False):
            response = client.get("/logs")
            self.assertEqual(response.status_code, 404)

    def test_logs_success(self):
        with patch("api_manager.os.path.exists", return_value=True), \
             patch("builtins.open", mock_open(read_data="log content")):
            response = client.get("/logs")
            self.assertEqual(response.status_code, 200)
            self.assertEqual(response.text, "log content")

    def test_speakers(self):
        mock_cursor = MagicMock()
        mock_cursor.fetchall.return_value = [(1, "Speaker1")]
        mock_conn = MagicMock()
        mock_conn.cursor.return_value = mock_cursor

        with patch("api_manager.get_db_connection", return_value=mock_conn):
            response = client.get("/speakers")
            self.assertEqual(response.status_code, 200)

    def test_reload_success(self):
        with patch("api_manager.requests.post") as mock_post:
            mock_post.return_value.status_code = 200
            response = client.get("/reload/1")
            self.assertEqual(response.status_code, 200)
            self.assertIn("reloaded successfully", response.json()["message"].lower())

    def test_reload_failure(self):
        with patch("api_manager.requests.post") as mock_post:
            mock_post.return_value.status_code = 400
            response = client.get("/reload/99")
            self.assertEqual(response.status_code, 400)

    def test_play_success(self):
        with patch("api_manager.requests.post") as mock_post:
            mock_post.return_value.status_code = 200
            response = client.get("/play/1")
            self.assertEqual(response.status_code, 200)
            self.assertIn("Playback started", response.json()["message"])

    def test_play_failure(self):
        with patch("api_manager.requests.post") as mock_post:
            mock_post.return_value.status_code = 400
            response = client.get("/play/99")
            self.assertEqual(response.status_code, 400)

    def test_stop_success(self):
        with patch("api_manager.requests.get") as mock_get:
            mock_get.return_value.status_code = 200
            response = client.post("/stop")
            self.assertEqual(response.status_code, 200)
            self.assertEqual(response.json()["message"], "Playback stopped")

    def test_skip_success(self):
        with patch("api_manager.requests.get") as mock_get:
            mock_get.return_value.status_code = 200
            response = client.post("/skip")
            self.assertEqual(response.status_code, 200)
            self.assertEqual(response.json()["message"], "Next track")

    def test_update_status_nightmode_insert(self):
        mock_cursor = MagicMock()
        mock_cursor.fetchone.return_value = None
        mock_conn = MagicMock()
        mock_conn.cursor.return_value = mock_cursor

        with patch("api_manager.get_db_connection", return_value=mock_conn):
            response = client.put("/status-nightmode", json={"room_id": 1, "status": True})
            self.assertEqual(response.status_code, 200)
            self.assertIn("erfolgreich", response.json()["message"])

    def test_update_status_nightmode_update(self):
        mock_cursor = MagicMock()
        mock_cursor.fetchone.return_value = (1,)
        mock_conn = MagicMock()
        mock_conn.cursor.return_value = mock_cursor

        with patch("api_manager.get_db_connection", return_value=mock_conn):
            response = client.put("/status-nightmode", json={"room_id": 2, "status": False})
            self.assertEqual(response.status_code, 200)
            self.assertIn("erfolgreich", response.json()["message"])


# -----------------------------
# Pytest style tests
# -----------------------------
@patch("api_manager.get_db_connection")
def test_update_nightmode_times_insert(mock_get_conn):
    mock_conn = MagicMock()
    mock_cursor = MagicMock()
    mock_cursor.fetchone.return_value = None
    mock_conn.cursor.return_value = mock_cursor
    mock_get_conn.return_value = mock_conn

    response = client.put("/nightmode-times", json={"room_id": 1, "start_time": "22:00", "end_time": "06:00"})
    assert response.status_code == 200
    assert "Neuer Eintrag" in response.json()["message"]

@patch("api_manager.get_db_connection")
def test_update_nightmode_times_update(mock_get_conn):
    mock_conn = MagicMock()
    mock_cursor = MagicMock()
    mock_cursor.fetchone.return_value = (1,)
    mock_conn.cursor.return_value = mock_cursor
    mock_get_conn.return_value = mock_conn

    response = client.put("/nightmode-times", json={"room_id": 2, "start_time": "20:00", "end_time": "05:00"})
    assert response.status_code == 200
    assert "aktualisiert" in response.json()["message"]

def test_update_nightmode_times_missing_room_id():
    response = client.put("/nightmode-times", json={"start_time": "20:00", "end_time": "06:00"})
    assert response.status_code == 400

@patch("api_manager.get_db_connection")
def test_update_status_ecomode_insert(mock_get_conn):
    mock_conn = MagicMock()
    mock_cursor = MagicMock()
    mock_cursor.fetchone.return_value = (False,)
    mock_conn.cursor.return_value = mock_cursor
    mock_get_conn.return_value = mock_conn

    response = client.put("/status-ecomode-only-status", json={"status": True})
    assert response.status_code == 200
    assert "hinzugefügt" in response.json()["message"]

@patch("api_manager.get_db_connection")
def test_update_status_ecomode_update(mock_get_conn):
    mock_conn = MagicMock()
    mock_cursor = MagicMock()
    mock_cursor.fetchone.return_value = (True,)
    mock_conn.cursor.return_value = mock_cursor
    mock_get_conn.return_value = mock_conn

    response = client.put("/status-ecomode-only-status", json={"status": False})
    assert response.status_code == 200
    assert "aktualisiert" in response.json()["message"]

def test_update_status_ecomode_missing_status():
    response = client.put("/status-ecomode-only-status", json={})
    assert response.status_code == 400

@patch("api_manager.get_db_connection")
def test_update_next_timed_playback_insert(mock_get_conn):
    mock_conn = MagicMock()
    mock_cursor = MagicMock()
    mock_cursor.fetchone.return_value = None
    mock_conn.cursor.return_value = mock_cursor
    mock_get_conn.return_value = mock_conn

    response = client.put("/next-timed-playback-times", json={
        "room_id": 5, "start_time": "07:00", "end_time": "09:00", "playlist_id": 10
    })
    assert response.status_code == 200
    assert "Neuer Eintrag" in response.json()["message"]

@patch("api_manager.get_db_connection")
def test_update_next_timed_playback_update(mock_get_conn):
    mock_conn = MagicMock()
    mock_cursor = MagicMock()
    mock_cursor.fetchone.return_value = (1,)
    mock_conn.cursor.return_value = mock_cursor
    mock_get_conn.return_value = mock_conn

    response = client.put("/next-timed-playback-times", json={
        "room_id": 6, "start_time": "10:00", "end_time": "12:00", "playlist_id": 20
    })
    assert response.status_code == 200
    assert "aktualisiert" in response.json()["message"]

def test_update_next_timed_playback_missing_room_id():
    response = client.put("/next-timed-playback-times", json={
        "start_time": "10:00", "end_time": "12:00", "playlist_id": 99
    })
    assert response.status_code == 400


if __name__ == "__main__":
    unittest.main()
