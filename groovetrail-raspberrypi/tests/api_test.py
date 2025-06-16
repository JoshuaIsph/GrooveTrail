import unittest
import pytest
from fastapi.testclient import TestClient
from unittest.mock import patch, mock_open, MagicMock
import sys
import os

# Setup path to import your app
sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), '../src/api/src')))

import requests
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
class PlaylistManagementTestSuite(unittest.TestCase):

    @patch("api_manager.requests.get")
    def test_get_current_playlist_id_success(self, mock_get):
        mock_get.return_value.status_code = 200
        mock_get.return_value.json.return_value = {"current_playlist_id": 123}

        result = get_current_playlist_id()
        self.assertEqual(result, 123)

    @patch("api_manager.requests.get")
    def test_get_current_playlist_id_failure(self, mock_get):
        mock_get.side_effect = requests.RequestException("Service unavailable")
        from api_manager import get_current_playlist_id, current_playlist_id_cache
        old_cache = current_playlist_id_cache
        result = get_current_playlist_id()
        self.assertEqual(result, old_cache)  # Should not change

    @patch("api_manager.requests.get")
    def test_get_current_song_name_success(self, mock_get):
        mock_get.return_value.status_code = 200
        mock_get.return_value.json.return_value = {"current_song_name": "Test Song"}
        from api_manager import client
        response = client.get("/current-song-name")
        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.json()["current_song_name"], "Test Song")

    @patch("api_manager.requests.get")
    def test_get_current_song_name_failure(self, mock_get):
        mock_get.side_effect = requests.RequestException("Connection failed")
        response = client.get("/current-song-name")
        self.assertEqual(response.status_code, 500)
        self.assertIn("Fehler", response.json()["error"])

    @patch("api_manager.requests.get")
    def test_is_playlist_playing_true(self, mock_get):
        mock_get.return_value.status_code = 200
        mock_get.return_value.json.return_value = {"current_playlist_id": 5}
        from api_manager import is_playlist_playing
        self.assertTrue(is_playlist_playing(5))

    @patch("api_manager.requests.get")
    def test_is_playlist_playing_false(self, mock_get):
        mock_get.return_value.status_code = 200
        mock_get.return_value.json.return_value = {"current_playlist_id": 10}
        from api_manager import is_playlist_playing
        self.assertFalse(is_playlist_playing(99))

    def test_get_playlist_info_found(self):
        mock_cursor = MagicMock()
        mock_cursor.execute.return_value = None
        mock_cursor.fetchone.return_value = (1, True)
        from api_manager import get_playlist_info
        result = get_playlist_info(1, mock_cursor)
        self.assertEqual(result, (True, True))

    def test_get_playlist_info_not_found(self):
        mock_cursor = MagicMock()
        mock_cursor.execute.return_value = None
        mock_cursor.fetchone.return_value = None
        from api_manager import get_playlist_info
        result = get_playlist_info(999, mock_cursor)
        self.assertEqual(result, (False, False))

    @patch("api_manager.fetch_and_save_playlist", return_value=True)
    @patch("api_manager.delete_playlist")
    @patch("api_manager.stop")
    @patch("api_manager.play")
    def test_handle_playlist_not_in_db_success(self, mock_play, mock_stop, mock_delete, mock_fetch):
        mock_cursor = MagicMock()
        mock_cursor.execute.side_effect = [
            None,
            None
        ]
        mock_cursor.fetchall.return_value = [(1,), (2,)]
        from api_manager import handle_playlist_not_in_db
        result = handle_playlist_not_in_db(123, mock_cursor)
        self.assertIn("fetched, saved, and started", result["message"])

    @patch("api_manager.fetch_and_save_playlist", return_value=False)
    @patch("api_manager.delete_playlist")
    @patch("api_manager.stop")
    def test_handle_playlist_not_in_db_failure(self, mock_stop, mock_delete, mock_fetch):
        mock_cursor = MagicMock()
        mock_cursor.fetchall.return_value = []
        from api_manager import handle_playlist_not_in_db
        with self.assertRaises(Exception):
            handle_playlist_not_in_db(321, mock_cursor)

    @patch("api_manager.requests.get")
    @patch("api_manager.compare_songs")
    @patch("api_manager.reload")
    @patch("api_manager.token_manager.get_token", return_value="dummy")
    def test_compare_and_reload_if_same_success(self, mock_token, mock_reload, mock_compare, mock_get):
        mock_get.return_value.json.return_value = {"songs": []}
        mock_get.return_value.status_code = 200
        from api_manager import compare_and_reload_if_same
        mock_cursor = MagicMock()
        result = compare_and_reload_if_same(1, mock_cursor)
        self.assertIn("already playing", result["message"])

    @patch("api_manager.requests.get", side_effect=Exception("API failed"))
    @patch("api_manager.token_manager.get_token", return_value="dummy")
    def test_compare_and_reload_if_same_failure(self, mock_token, mock_get):
        from api_manager import compare_and_reload_if_same
        mock_cursor = MagicMock()
        result = compare_and_reload_if_same(1, mock_cursor)
        self.assertIn("sync failed", result["message"])

    @patch("api_manager.requests.get")
    @patch("api_manager.compare_songs")
    @patch("api_manager.stop")
    @patch("api_manager.play")
    @patch("api_manager.token_manager.get_token", return_value="dummy")
    def test_start_playlist_from_db_success(self, mock_token, mock_play, mock_stop, mock_compare, mock_get):
        mock_get.return_value.json.return_value = {"songs": []}
        from api_manager import start_playlist_from_db
        mock_cursor = MagicMock()
        result = start_playlist_from_db(22, mock_cursor)
        self.assertIn("Playback started", result["message"])


if __name__ == "__main__":
    unittest.main()
