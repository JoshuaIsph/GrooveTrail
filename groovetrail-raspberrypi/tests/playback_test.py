import sys
import unittest
import pytest
from unittest.mock import patch, MagicMock
import os
sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), '../src/playback/src')))
from playback_manager import app
client = app.test_client()


from unittest.mock import patch, MagicMock

@patch("playback_manager.PlaylistManager.start_playback", return_value=True)
def test_play_playlist_success(mock_start_playback):
    response = client.post("/play/1")
    assert response.status_code == 200
    assert response.get_json() == {"status": "playing", "playlist_id": 1}


@patch("playback_manager.get_db_connection")
def test_play_playlist_not_found(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.fetchone.return_value = None
    mock_get_db_connection.return_value = mock_conn

    response = client.post("/play/999")
    assert response.status_code == 400
    assert response.get_json() == {"status": "failed to start playback", "playlist_id": 999}
def test_stop_playback_success():
    response = client.get("/stop")
    assert response.status_code == 200
    assert response.get_json() == {"status": "stopped"}

def test_next_track_success():
    response = client.get("/next")
    assert response.status_code == 200
    assert response.get_json() == {"status": "next track"}

def test_previous_track_success():
    response = client.get("/previous")
    assert response.status_code == 200
    assert response.get_json() == {"status": "previous track"}

@patch("playback_manager.get_db_connection")
def test_reload_playlist_success(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.fetchone.return_value = [1]
    mock_get_db_connection.return_value = mock_conn

    response = client.post("/reload/1")
    assert response.status_code == 200
    assert "status" in response.get_json()

def test_current_playlist_id_returns_none():
    response = client.get("/current-playlist-id")
    assert response.status_code == 200
    assert response.get_json() == {"current_playlist_id": None}

def test_current_song_name_returns_none():
    response = client.get("/current-song")
    assert response.status_code == 200
    assert response.get_json() == {"current_song_name": None}

def test_current_song_id_returns_none():
    response = client.get("/current-song-id")
    assert response.status_code == 200
    assert response.get_json() == {"current_song_id": None}

if __name__ == '__main__':
    unittest.main()
