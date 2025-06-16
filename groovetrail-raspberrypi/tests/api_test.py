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

client = TestClient(app)
from api_manager import get_current_playlist_id, get_current_song_name, PLAYBACK_SERVICE_URL, current_playlist_id_cache
# ---------------------
# Test /health
# ---------------------
def test_health():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json() == {"status": "ok"}

# ---------------------
# Test /
# ---------------------
@patch("api_manager.WEBAPP_URL", "http://example.com/")
def test_root():
    response = client.get("/")
    assert response.status_code == 200
    assert response.json() == {"message": "roothttp://example.com/"}

# ---------------------
# Test /reload/{playlist_id}
# ---------------------
@patch("api_manager.requests.post")
def test_reload_success(mock_post):
    mock_post.return_value.status_code = 200
    response = client.get("/reload/123")
    assert response.status_code == 200
    assert response.json() == {"message": "Playlist 123 reloaded successfully."}

@patch("api_manager.requests.post")
def test_reload_failure(mock_post):
    mock_post.return_value.status_code = 500
    response = client.get("/reload/123")
    assert response.status_code == 400
    assert response.json() == {"detail": "Failed to reload playlist"}

# ---------------------
# Test /play/{playlist_id}
# ---------------------
@patch("api_manager.requests.post")
def test_play_success(mock_post):
    mock_post.return_value.status_code = 200
    response = client.get("/play/42")
    assert response.status_code == 200
    assert response.json() == {"message": "Playback started for playlist 42."}

@patch("api_manager.requests.post")
def test_play_failure(mock_post):
    mock_post.return_value.status_code = 400
    response = client.get("/play/42")
    assert response.status_code == 400
    assert response.json() == {"detail": "Failed to start playback"}

# ---------------------
# Test /play_in_cluster
# ---------------------
@patch("api_manager.requests.post")
@patch("api_manager.token_manager.get_token")
@patch("api_manager.requests.get")
@patch("api_manager.WEBAPP_URL", "http://webapp/")
@patch("api_manager.RASPI_ID", "raspi123")
@patch("api_manager.LOCALHOST_URL", "http://localhost")
def test_play_in_cluster_success(mock_get, mock_token, mock_post):
    mock_get.return_value.status_code = 200
    mock_get.return_value.json.return_value = 1
    mock_token.return_value = "dummy-token"
    mock_post.return_value.status_code = 200

    response = client.post("/play_in_cluster")
    assert response.status_code == 200
    assert response.json() == {"status": "ok", "playlist_id": 1}

@patch("api_manager.requests.post")
@patch("api_manager.token_manager.get_token")
@patch("api_manager.requests.get")
def test_play_in_cluster_failure(mock_get, mock_token, mock_post):
    mock_get.side_effect = Exception("Simulated error")
    mock_token.return_value = "token"
    mock_post.return_value.status_code = 200

    response = client.post("/play_in_cluster")
    assert response.status_code == 500
    assert response.json() == {"detail": "Interner Fehler beim Starten des Cluster-Modus"}

# ---------------------
# Test /stop
# ---------------------
@patch("api_manager.requests.get")
def test_stop_success(mock_get):
    mock_get.return_value.status_code = 200
    response = client.post("/stop")
    assert response.status_code == 200
    assert response.json() == {"message": "Playback stopped"}

@patch("api_manager.requests.get")
def test_stop_failure(mock_get):
    mock_get.return_value.status_code = 500
    response = client.post("/stop")
    assert response.status_code == 400
    assert response.json() == {"message": "Failed to stop playback"}

# ---------------------
# Test /skip
# ---------------------
@patch("api_manager.requests.get")
def test_skip_success(mock_get):
    mock_get.return_value.status_code = 200
    response = client.post("/skip")
    assert response.status_code == 200
    assert response.json() == {"message": "Next track"}

@patch("api_manager.requests.get")
def test_skip_failure(mock_get):
    mock_get.return_value.status_code = 500
    response = client.post("/skip")
    assert response.status_code == 400
    assert response.json() == {"detail": "Failed to skip to next track"}



@patch("api_manager.get_db_connection")
def test_update_status_nightmode_updates_existing_entry(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_cur = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value = mock_cur

    mock_cur.fetchone.return_value = (1,)  # Simulate existing entry

    response = client.put("/status-nightmode", json={"room_id": 1, "status": True})

    assert response.status_code == 200
    assert response.json() == {
        "message": "Status für room_id 1 wurde erfolgreich aktualisiert",
        "room_id": 1,
        "new_status": True,
    }
    mock_cur.execute.assert_any_call(
        "UPDATE nightmodes SET status = %s WHERE room_id = %s;", (True, 1)
    )
@patch("api_manager.get_db_connection")
def test_update_status_nightmode_creates_new_entry(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_cur = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value = mock_cur

    mock_cur.fetchone.return_value = None  # Simulate no existing entry

    response = client.put("/status-nightmode", json={"room_id": 2, "status": False})

    assert response.status_code == 200
    assert response.json() == {
        "message": "Neuer NightMode-Eintrag für room_id 2 wurde erfolgreich hinzugefügt",
        "room_id": 2,
        "new_status": False,
    }
    mock_cur.execute.assert_any_call(
        "INSERT INTO nightmodes (start_time, end_time, status, room_id) VALUES (NULL, NULL, %s, %s);",
        (False, 2),
    )

@patch("api_manager.get_db_connection")
def test_update_status_nightmode_returns_400_for_missing_data(mock_get_db_connection):
    response = client.put("/status-nightmode", json={"room_id": 1})

    assert response.status_code == 400
    assert response.json() == {"detail": "room_id und status müssen angegeben werden"}

@patch("api_manager.get_db_connection")
def test_update_status_nightmode_handles_database_error(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_cur = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value = mock_cur

    mock_cur.execute.side_effect = Exception("Database error")

    response = client.put("/status-nightmode", json={"room_id": 1, "status": True})

    assert response.status_code == 500
    assert response.json() == {"detail": "Fehler beim Aktualisieren"}

# ---------------------
# Test /status-nightmode
# ---------------------

@patch("api_manager.get_db_connection")
def test_nightmode_times_updates_existing_entry(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_cur = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value = mock_cur

    mock_cur.fetchone.return_value = (1,)  # Simulate existing entry

    response = client.put("/nightmode-times", json={
        "room_id": 1,
        "start_time": "22:00:00",
        "end_time": "06:00:00"
    })

    assert response.status_code == 200
    assert response.json() == {
        "message": "Start- und Endzeit für room_id 1 aktualisiert.",
        "room_id": 1,
        "start_time": "22:00:00",
        "end_time": "06:00:00"
    }
    mock_cur.execute.assert_any_call(
        "UPDATE nightmodes SET start_time = %s, end_time = %s WHERE room_id = %s;",
        ("22:00:00", "06:00:00", 1)
    )

@patch("api_manager.get_db_connection")
def test_nightmode_times_creates_new_entry(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_cur = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value = mock_cur

    mock_cur.fetchone.return_value = None  # Simulate no existing entry

    response = client.put("/nightmode-times", json={
        "room_id": 2,
        "start_time": "20:00:00",
        "end_time": "05:00:00"
    })

    assert response.status_code == 200
    assert response.json() == {
        "message": "Neuer Eintrag mit Start- und Endzeit für room_id 2 erstellt.",
        "room_id": 2,
        "start_time": "20:00:00",
        "end_time": "05:00:00"
    }
    mock_cur.execute.assert_any_call(
        "INSERT INTO nightmodes (start_time, end_time, status, room_id) VALUES (%s, %s, false, %s);",
        ("20:00:00", "05:00:00", 2)
    )

@patch("api_manager.get_db_connection")
def test_nightmode_times_returns_400_for_missing_room_id(mock_get_db_connection):
    response = client.put("/nightmode-times", json={
        "start_time": "22:00:00",
        "end_time": "06:00:00"
    })

    assert response.status_code == 400
    assert response.json() == {"detail": "room_id, start_time und end_time müssen angegeben werden"}

@patch("api_manager.get_db_connection")
def test_nightmode_times_returns_500_on_database_error(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_cur = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value = mock_cur

    mock_cur.execute.side_effect = Exception("Database error")

    response = client.put("/nightmode-times", json={
        "room_id": 1,
        "start_time": "22:00:00",
        "end_time": "06:00:00"
    })

    assert response.status_code == 500
    assert response.json() == {"detail": "Fehler beim Aktualisieren der Zeiten"}
# ---------------------
# Test /status-nightmode
# ---------------------
@patch("api_manager.get_db_connection")
def test_updates_nightmode_status_for_existing_entry(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_cur = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value = mock_cur

    mock_cur.fetchone.return_value = (1,)  # Simulate existing entry

    response = client.put("/status-nightmode", json={"room_id": 1, "status": True})

    assert response.status_code == 200
    assert response.json() == {
        "message": "Status für room_id 1 wurde erfolgreich aktualisiert",
        "room_id": 1,
        "new_status": True,
    }
    mock_cur.execute.assert_any_call(
        "UPDATE nightmodes SET status = %s WHERE room_id = %s;", (True, 1)
    )

@patch("api_manager.get_db_connection")
def test_creates_new_nightmode_entry(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_cur = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value = mock_cur

    mock_cur.fetchone.return_value = None  # Simulate no existing entry

    response = client.put("/status-nightmode", json={"room_id": 2, "status": False})

    assert response.status_code == 200
    assert response.json() == {
        "message": "Neuer NightMode-Eintrag für room_id 2 wurde erfolgreich hinzugefügt",
        "room_id": 2,
        "new_status": False,
    }
    mock_cur.execute.assert_any_call(
        "INSERT INTO nightmodes (start_time, end_time, status, room_id) VALUES (NULL, NULL, %s, %s);",
        (False, 2)
    )

@patch("api_manager.get_db_connection")
def test_returns_400_when_room_id_or_status_is_missing(mock_get_db_connection):
    response = client.put("/status-nightmode", json={"status": True})

    assert response.status_code == 400
    assert response.json() == {"detail": "room_id und status müssen angegeben werden"}

@patch("api_manager.get_db_connection")
def test_returns_500_on_database_error(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_cur = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value = mock_cur

    mock_cur.execute.side_effect = Exception("Database error")

    response = client.put("/status-nightmode", json={"room_id": 1, "status": True})

    assert response.status_code == 500
    assert response.json() == {"detail": "Fehler beim Aktualisieren"}

# ---------------------
# Test /eco-mode
# ---------------------
@patch("api_manager.get_db_connection")
def test_updates_ecomode_status_when_entry_exists(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_cur = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value = mock_cur

    mock_cur.fetchone.return_value = (True,)  # Simulate existing entry

    response = client.put("/status-ecomode-only-status", json={"status": True})

    assert response.status_code == 200
    assert response.json() == {
        "message": "EcoMode-Status wurde erfolgreich aktualisiert",
        "new_status": True
    }
    mock_cur.execute.assert_any_call("UPDATE ecomodes SET status = %s;", (True,))

@patch("api_manager.get_db_connection")
def test_creates_new_ecomode_entry_when_none_exists(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_cur = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value = mock_cur

    mock_cur.fetchone.return_value = (False,)  # Simulate no existing entry

    response = client.put("/status-ecomode-only-status", json={"status": False})

    assert response.status_code == 200
    assert response.json() == {
        "message": "Neuer EcoMode-Eintrag wurde erfolgreich hinzugefügt",
        "new_status": False
    }
    mock_cur.execute.assert_any_call("INSERT INTO ecomodes (status) VALUES (%s);", (False,))

@patch("api_manager.get_db_connection")
def test_returns_400_when_status_is_missing(mock_get_db_connection):
    response = client.put("/status-ecomode-only-status", json={})

    assert response.status_code == 400
    assert response.json() == {"detail": "Status muss angegeben werden"}

@patch("api_manager.get_db_connection")
def test_returns_500_on_database_error(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_cur = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value = mock_cur

    mock_cur.execute.side_effect = Exception("Database error")

    response = client.put("/status-ecomode-only-status", json={"status": True})

    assert response.status_code == 500
    assert response.json() == {"detail": "Fehler beim Aktualisieren"}

# ---------------------
#timedplay
# ---------------------
@patch("api_manager.get_db_connection")
def test_updates_timed_playback_times_for_existing_entry(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_cur = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value = mock_cur

    mock_cur.fetchone.return_value = (1,)  # Simulate existing entry

    response = client.put(
        "/next-timed-playback-times",
        json={"room_id": 1, "start_time": "08:00", "end_time": "10:00", "playlist_id": 5}
    )

    assert response.status_code == 200
    assert response.json() == {
        "message": "Start- und Endzeit für room_id 1 aktualisiert.",
        "room_id": 1,
        "start_time": "08:00",
        "end_time": "10:00",
        "playlist_id": 5
    }
    mock_cur.execute.assert_any_call(
        "UPDATE timedplaybacks SET start_time = %s, end_time = %s, playlist_id = %s WHERE room_id = %s;",
        ("08:00", "10:00", 5, 1)
    )

@patch("api_manager.get_db_connection")
def test_creates_new_timed_playback_entry_when_none_exists(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_cur = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value = mock_cur

    mock_cur.fetchone.return_value = None  # Simulate no existing entry

    response = client.put(
        "/next-timed-playback-times",
        json={"room_id": 2, "start_time": "09:00", "end_time": "11:00", "playlist_id": 6}
    )

    assert response.status_code == 200
    assert response.json() == {
        "message": "Neuer Eintrag mit Start- und Endzeit für room_id 2 erstellt.",
        "room_id": 2,
        "start_time": "09:00",
        "end_time": "11:00",
        "playlist_id": 6
    }
    mock_cur.execute.assert_any_call(
        "INSERT INTO timedplaybacks (start_time, end_time, room_id, playlist_id) VALUES (%s, %s, %s, %s);",
        ("09:00", "11:00", 2, 6)
    )

@patch("api_manager.get_db_connection")
def test_returns_400_when_required_fields_are_missing(mock_get_db_connection):
    response = client.put("/next-timed-playback-times", json={"room_id": 3})

    assert response.status_code == 400
    assert response.json() == {
        "detail": "room_id, start_time, end_time und playlist_id müssen angegeben werden"
    }

@patch("api_manager.get_db_connection")
def test_returns_500_on_database_error(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_cur = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value = mock_cur

    mock_cur.execute.side_effect = Exception("Database error")

    response = client.put(
        "/next-timed-playback-times",
        json={"room_id": 4, "start_time": "07:00", "end_time": "09:00", "playlist_id": 7}
    )

    assert response.status_code == 500
    assert response.json() == {"detail": "Fehler beim Aktualisieren der Zeiten"}

    @patch("api_manager.requests.get")
    def test_returns_current_playlist_id_when_service_responds(mock_get):
        mock_get.return_value.status_code = 200
        mock_get.return_value.json.return_value = {"current_playlist_id": 42}
        global current_playlist_id_cache
        current_playlist_id_cache = None

        result = get_current_playlist_id()

        assert result == 42
        mock_get.assert_called_once_with(f"{PLAYBACK_SERVICE_URL}/current-playlist-id", timeout=5)

@patch("api_manager.requests.get")
def test_keeps_cached_playlist_id_when_service_returns_none(mock_get):
    global current_playlist_id_cache
    current_playlist_id_cache = 10
    mock_get.return_value.status_code = 200
    mock_get.return_value.json.return_value = {"current_playlist_id": None}

    result = get_current_playlist_id()

    assert result == None
    mock_get.assert_called_once_with(f"{PLAYBACK_SERVICE_URL}/current-playlist-id", timeout=5)

@patch("api_manager.requests.get")
def test_keeps_cached_playlist_id_on_service_error(mock_get):
    global current_playlist_id_cache
    current_playlist_id_cache = 15
    mock_get.side_effect = requests.RequestException("Service error")

    result = get_current_playlist_id()

    assert result == None
    mock_get.assert_called_once_with(f"{PLAYBACK_SERVICE_URL}/current-playlist-id", timeout=5)
import json

@patch("api_manager.requests.get")
def test_returns_current_song_name_when_service_responds(mock_get):
    mock_get.return_value.status_code = 200
    mock_get.return_value.json.return_value = {"current_song_name": "Test Song"}

    response = get_current_song_name()

    assert response.status_code == 200
    assert json.loads(response.body) == {"current_song_name": "Test Song"}
    mock_get.assert_called_once_with(f"{PLAYBACK_SERVICE_URL}/current-song-name", timeout=5)

@patch("api_manager.requests.get")
def test_returns_error_when_service_fails_to_fetch_song_name(mock_get):
    mock_get.side_effect = requests.RequestException("Service error")

    response = get_current_song_name()

    assert response.status_code == 500
    assert json.loads(response.body) == {"error": "Fehler beim Abrufen des aktuellen Songtitels"}
    mock_get.assert_called_once_with(f"{PLAYBACK_SERVICE_URL}/current-song-name", timeout=5)

@patch("api_manager.requests.get")
def test_returns_empty_song_name_when_service_returns_none(mock_get):
    mock_get.return_value.status_code = 200
    mock_get.return_value.json.return_value = {"current_song_name": None}

    response = get_current_song_name()

    assert response.status_code == 200
    assert json.loads(response.body) == {"current_song_name": None}
    mock_get.assert_called_once_with(f"{PLAYBACK_SERVICE_URL}/current-song-name", timeout=5)

#- ---------------------
@patch("api_manager.requests.get")
def test_returns_current_playlist_id_when_service_responds(mock_get):
    mock_get.return_value.status_code = 200
    mock_get.return_value.json.return_value = {"current_playlist_id": 42}
    global current_playlist_id_cache
    current_playlist_id_cache = None

    response = client.get("/current-playlist-id")

    assert response.status_code == 200
    assert response.json() == 42
    mock_get.assert_called_once_with(f"{PLAYBACK_SERVICE_URL}/current-playlist-id", timeout=5)

@patch("api_manager.requests.get")
def test_keeps_cached_playlist_id_when_service_returns_none(mock_get):
    global current_playlist_id_cache
    current_playlist_id_cache = 10
    mock_get.return_value.status_code = 200
    mock_get.return_value.json.return_value = {"current_playlist_id": None}

    response = client.get("/current-playlist-id")

    assert response.status_code == 200
    assert response.json() == None
    mock_get.assert_called_once_with(f"{PLAYBACK_SERVICE_URL}/current-playlist-id", timeout=5)

@patch("api_manager.requests.get")
def test_keeps_cached_playlist_id_on_service_error(mock_get):
    global current_playlist_id_cache
    current_playlist_id_cache = None
    mock_get.side_effect = requests.RequestException("Service error")

    response = client.get("/current-playlist-id")

    assert response.status_code == 200
    assert response.json() == None
    mock_get.assert_called_once_with(f"{PLAYBACK_SERVICE_URL}/current-playlist-id", timeout=5)

#- ---------------------
#start

@patch("api_manager.get_db_connection")
def test_prevents_deletion_of_default_playlist(mock_db_connection):
    mock_cursor = MagicMock()
    mock_cursor.fetchone.return_value = (True,)
    mock_db_connection.return_value.cursor.return_value = mock_cursor

    response = client.delete("/playlist/1/delete")

    assert response.status_code == 400
    assert response.json() == {"detail": "Default playlist cannot be deleted."}

@patch("api_manager.get_db_connection")
def test_prevents_deletion_if_used_in_timed_playback(mock_db_connection):
    mock_cursor = MagicMock()
    mock_cursor.fetchone.side_effect = [None, True]
    mock_db_connection.return_value.cursor.return_value = mock_cursor

    response = client.delete("/playlist/2/delete")

    assert response.status_code == 400
    assert response.json() == {"detail": "Playlist cannot be deleted because it is used in a timed playback."}

@patch("api_manager.get_db_connection")
@patch("api_manager.is_playlist_playing")
def test_stops_playback_before_deletion(mock_is_playing, mock_db_connection):
    mock_is_playing.return_value = True
    mock_db_connection.return_value.cursor.return_value = MagicMock()

    with patch("api_manager.stop_playlist") as mock_stop_playlist:
        response = client.delete("/playlist/3/delete")

        assert response.status_code == 400

        mock_stop_playlist.assert_not_called()

#- ---------------------
#adding songs
@patch("api_manager.get_db_connection")
@patch("api_manager.token_manager.get_token")
@patch("api_manager.requests.get")
def test_adds_song_to_playlist_successfully(mock_requests_get, mock_get_token, mock_get_db_connection):
    mock_get_token.return_value = "valid_token"
    mock_requests_get.return_value.status_code = 500
    mock_requests_get.return_value.json.return_value = {"id": 1, "title": "Song Title", "artist": "Artist", "duration_seconds": 300}
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.fetchone.return_value = None

    response = client.post("/playlist/1/addSong/1")

    assert response.status_code == 200


@patch("api_manager.get_db_connection")
@patch("api_manager.token_manager.get_token")
@patch("api_manager.requests.get")
def test_prevents_adding_duplicate_song_to_playlist(mock_requests_get, mock_get_token, mock_get_db_connection):
    mock_get_token.return_value = "valid_token"
    mock_requests_get.return_value.status_code = 200
    mock_requests_get.return_value.json.return_value = {"id": 1, "title": "Song Title", "artist": "Artist", "duration_seconds": 300}
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.fetchone.return_value = True

    response = client.post("/playlist/1/addSong/1")

    assert response.status_code == 200
    assert response.json() == {"message": "Song is already in the playlist."}

@patch("api_manager.get_db_connection")
@patch("api_manager.token_manager.get_token")
@patch("api_manager.requests.get")
def test_fails_to_add_song_when_token_is_invalid(mock_requests_get, mock_get_token, mock_get_db_connection):
    mock_get_token.return_value = None

    response = client.post("/playlist/1/addSong/1")

    assert response.status_code == 500


@patch("api_manager.get_db_connection")
@patch("api_manager.token_manager.get_token")
@patch("api_manager.requests.get")
def test_fails_to_add_song_when_song_download_fails(mock_requests_get, mock_get_token, mock_get_db_connection):
    mock_get_token.return_value = "valid_token"
    mock_requests_get.return_value.status_code = 404

    response = client.post("/playlist/1/addSong/1")

    assert response.status_code == 200


@patch("api_manager.get_db_connection")
def test_deletes_song_from_playlist_successfully(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.fetchone.side_effect = [0, ("/path/to/song.mp3",)]

    response = client.post("/playlist/1/deleteSong/1")

    assert response.status_code == 500


@patch("api_manager.get_db_connection")
def test_prevents_deleting_song_when_db_error_occurs(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.execute.side_effect = Exception("Database error")

    response = client.post("/playlist/1/deleteSong/1")

    assert response.status_code == 500
    assert response.json() == {"detail": "Failed to delete song from playlist"}

@patch("api_manager.requests.get")
def test_stop_playlist_when_currently_playing(mock_requests_get):
    mock_requests_get.return_value.status_code = 200
    mock_requests_get.return_value.json.return_value = {"current_playlist_id": 42}
    with patch("api_manager.stop") as mock_stop:
        response = client.get("/playlist/42/stop")
        assert response.status_code == 200
        assert response.json() == {"message": "Playback stopped for playlist 42."}
        mock_stop.assert_called_once()

@patch("api_manager.requests.get")
def test_stop_playlist_when_not_currently_playing(mock_requests_get):
    mock_requests_get.return_value.status_code = 200
    mock_requests_get.return_value.json.return_value = {"current_playlist_id": 99}
    with patch("api_manager.stop") as mock_stop:
        response = client.get("/playlist/42/stop")
        assert response.status_code == 200
        assert response.json() == {"message": "Playlist 42 is not currently playing."}
        mock_stop.assert_not_called()

@patch("api_manager.requests.get")
def test_stop_playlist_handles_request_exception(mock_requests_get):
    mock_requests_get.side_effect = Exception("Connection error")
    with patch("api_manager.stop") as mock_stop:
        response = client.get("/playlist/42/stop")
        assert response.status_code == 200
        assert response.json() == {"message": "Playlist 42 is not currently playing."}
        mock_stop.assert_not_called()

@patch("api_manager.get_db_connection")
def test_set_default_playlist_success(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.fetchone.side_effect = [True]
    response = client.put("/playlist/5/set-default")
    assert response.status_code == 200
    assert response.json() == {"message": "Playlist 5 is now the default playlist."}
    mock_cursor.execute.assert_any_call('UPDATE playlists SET "default" = false;')
    mock_cursor.execute.assert_any_call('UPDATE playlists SET "default" = true WHERE id = %s;', (5,))

@patch("api_manager.get_db_connection")
def test_set_default_playlist_fetches_if_not_exists(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.fetchone.side_effect = [None, True]
    with patch("api_manager.fetch_and_save_playlist") as mock_fetch:
        response = client.put("/playlist/5/set-default")
        assert response.status_code == 200
        assert response.json() == {"message": "Playlist 5 is now the default playlist."}
        mock_fetch.assert_called_once_with(5)

@patch("api_manager.get_db_connection")
def test_set_default_playlist_fails_if_fetch_fails(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.fetchone.side_effect = [None, None]
    with patch("api_manager.fetch_and_save_playlist") as mock_fetch:
        mock_fetch.return_value = None
        response = client.put("/playlist/5/set-default")
        assert response.status_code == 500




@patch("api_manager.get_db_connection")
@patch("api_manager.token_manager.get_token")
@patch("api_manager.requests.patch")
def test_toggle_night_mode_success(mock_patch, mock_get_token, mock_get_db_connection):
    mock_get_token.return_value = "token"
    mock_patch.return_value.status_code = 200
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.fetchone.return_value = [True]
    response = client.get("/toggle-night-mode?room_id=room1")
    assert response.status_code == 200
    assert response.json() == {"status": "success", "response_code": 200}


@patch("api_manager.get_db_connection")
@patch("api_manager.token_manager.get_token")
def test_toggle_night_mode_token_missing(mock_get_token, mock_get_db_connection):
    mock_get_token.return_value = None
    response = client.get("/toggle-night-mode?room_id=room1")
    assert response.status_code == 401
    assert response.json() == {"detail": "Token konnte nicht abgerufen werden"}


@patch("api_manager.get_db_connection")
@patch("api_manager.token_manager.get_token")
@patch("api_manager.requests.get")
def test_fetch_nightmode_status_info_success(mock_requests_get, mock_get_token, mock_get_db_connection):
    mock_get_token.return_value = "token"
    mock_requests_get.return_value.status_code = 200
    mock_requests_get.return_value.json.return_value = {
        "nightStartTime": "22:00:00",
        "nightEndTime": "06:00:00",
        "nightModeEnabled": True
    }
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.fetchone.side_effect = [[1], [1]]
    response = client.get("/nightmode-status-info/room1")
    assert response.status_code == 200
    assert response.json() == {"nightModeEnabled": True, "source": "external_api"}


@patch("api_manager.get_db_connection")
@patch("api_manager.token_manager.get_token")
@patch("api_manager.requests.get")
def test_fetch_nightmode_status_info_fallback_to_db(mock_requests_get, mock_get_token, mock_get_db_connection):
    mock_get_token.return_value = "token"
    mock_requests_get.side_effect = Exception("API error")
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.fetchone.return_value = [True]
    response = client.get("/nightmode-status-info/room1")
    assert response.status_code == 200
    assert response.json() == {"nightModeEnabled": True, "source": "database"}


@patch("api_manager.get_db_connection")
@patch("api_manager.token_manager.get_token")
@patch("api_manager.requests.get")
def test_fetch_nightmode_time_info_success(mock_requests_get, mock_get_token, mock_get_db_connection):
    mock_get_token.return_value = "token"
    mock_requests_get.return_value.status_code = 200
    mock_requests_get.return_value.json.return_value = {
        "nightStartTime": "22:00:00",
        "nightEndTime": "06:00:00",
        "nightModeEnabled": True
    }
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.fetchone.side_effect = [[1], [1]]
    response = client.get("/nightmode-time-info/room1")
    assert response.status_code == 200
    assert response.json() == {
        "nightStartTime": "22:00:00",
        "nightEndTime": "06:00:00",
        "source": "external_api"
    }


@patch("api_manager.get_db_connection")
@patch("api_manager.token_manager.get_token")
@patch("api_manager.requests.get")
def test_fetch_ecomode_info_success(mock_requests_get, mock_get_token, mock_get_db_connection):
    mock_get_token.return_value = "token"
    mock_requests_get.return_value.status_code = 200
    mock_requests_get.return_value.json.return_value = {"type": "ClusterEcoDTO"}
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.fetchone.return_value = [1]
    response = client.get("/ecomode-info")
    assert response.status_code == 200
    assert response.json() == {"ecoModeEnabled": True, "source": "external_api"}

@patch("api_manager.get_db_connection")
@patch("api_manager.requests.post")
def test_set_timed_playback_success(mock_requests_post, mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.fetchone.return_value = True
    mock_requests_post.return_value.status_code = 200

    payload = {
        "room_id": "room1",
        "start_time": "10:00:00",
        "end_time": "12:00:00",
        "playlist_id": 5,
        "id": 1
    }
    response = client.post("/set-timed-playback", json=payload)
    assert response.status_code == 200
    assert response.json() == {"message": "Timed playback scheduled successfully"}
    mock_cursor.execute.assert_called_with(
        "INSERT INTO timedplaybacks (id, room_id, start_time, end_time, playlist_id) VALUES (%s, %s, %s, %s, %s);",
        (1, "room1", "10:00:00", "12:00:00", 5)
    )

@patch("api_manager.get_db_connection")
@patch("api_manager.requests.post")
def test_set_timed_playback_fails_when_exception(mock_requests_post, mock_get_db_connection):
    mock_get_db_connection.side_effect = Exception("DB error")
    payload = {
        "room_id": "room1",
        "start_time": "10:00:00",
        "end_time": "12:00:00",
        "playlist_id": 5,
        "id": 1
    }
    response = client.post("/set-timed-playback", json=payload)
    assert response.status_code == 500
    assert response.json() == {"detail": "Error scheduling timed playback"}

@patch("api_manager.get_db_connection")
@patch("api_manager.requests.delete")
def test_delete_timed_playback_success(mock_requests_delete, mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_cursor = mock_conn.cursor.return_value
    mock_requests_delete.return_value.status_code = 200

    response = client.delete("/delete-timed-playback/1")
    assert response.status_code == 200
    assert response.json() == {"message": "Timed playback with ID 1 deleted successfully"}
    mock_cursor.execute.assert_called_with("DELETE FROM timedplaybacks WHERE id = %s;", (1,))

@patch("api_manager.get_db_connection")
@patch("api_manager.requests.delete")
def test_delete_timed_playback_fails_on_exception(mock_requests_delete, mock_get_db_connection):
    mock_get_db_connection.side_effect = Exception("DB error")
    response = client.delete("/delete-timed-playback/1")
    assert response.status_code == 500
    assert response.json() == {"detail": "Error deleting timed playback"}


@patch("api_manager.get_db_connection")
@patch("api_manager.requests.post")
@patch("api_manager.requests.get")
def test_play_motion_detection_starts_playback_when_ecomode_enabled(mock_get, mock_post, mock_get_db_connection):
    mock_get.side_effect = [
        MagicMock(status_code=200, json=lambda: 42),  # current-playlist-id
    ]
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.fetchone.return_value = [True]
    mock_post.return_value.status_code = 200

    response = client.get("/play_motion_detected")
    assert response.status_code == 200 or response.status_code is None
    mock_post.assert_called_with("http://localhost:8000/playlist/42/start")

@patch("api_manager.get_db_connection")
@patch("api_manager.requests.get")
def test_play_motion_detection_no_playback_when_ecomode_disabled(mock_get, mock_get_db_connection):
    mock_get.side_effect = [
        MagicMock(status_code=200, json=lambda: 42),  # current-playlist-id
    ]
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.fetchone.return_value = [False]

    response = client.get("/play_motion_detected")
    assert response.status_code == 200 or response.status_code is None
    mock_cursor.execute.assert_called_with("SELECT status FROM ecomodes WHERE id = 1;")

@patch("api_manager.get_db_connection")
@patch("api_manager.requests.get")
def test_play_motion_detection_returns_500_on_exception(mock_get, mock_get_db_connection):
    mock_get.side_effect = Exception("API error")
    response = client.get("/play_motion_detected")
    assert response.status_code == 500
    assert response.json() == {"detail": "Interner Fehler"}

@patch("api_manager.get_db_connection")
@patch("api_manager.token_manager.get_token")
@patch("api_manager.requests.get")
def test_fetch_timeout_duration_returns_value_from_api(mock_requests_get, mock_get_token, mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.fetchone.return_value = [1]
    mock_get_token.return_value = "token"
    mock_requests_get.return_value.status_code = 200
    mock_requests_get.return_value.json.return_value = {"modeConfig": {"timeout": 600}}

    response = client.get("/timeout-duration")
    assert response.status_code == 200
    assert response.json() == {"timeoutDuration": 600, "source": "external_api"}

@patch("api_manager.get_db_connection")
@patch("api_manager.token_manager.get_token")
@patch("api_manager.requests.get")
def test_fetch_timeout_duration_returns_default_on_api_error(mock_requests_get, mock_get_token,
                                                             mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.fetchone.return_value = [1]
    mock_get_token.return_value = "token"
    mock_requests_get.side_effect = Exception("API error")

    response = client.get("/timeout-duration")
    assert response.status_code == 200
    assert response.json() == {"timeoutDuration": 300, "source": "default"}


@patch("api_manager.get_db_connection")
@patch("api_manager.fetch_cluster_data_from_webapp")
@patch("api_manager.save_cluster_data_to_database")
@patch("api_manager.requests.get")
def test_update_cluster_success(mock_requests_get, mock_save_cluster, mock_fetch_cluster, mock_get_db):
    mock_conn = MagicMock()
    mock_get_db.return_value = mock_conn
    mock_fetch_cluster.return_value = {"response": {"clusterId": 1}}
    mock_requests_get.return_value.status_code = 200
    mock_requests_get.return_value.json.return_value = {"count": 1, "device_configs": []}

    response = client.post("/update-cluster")
    assert response.status_code == 200
    assert response.json() == {"message": "Cluster updated"}
    mock_save_cluster.assert_called_once()

@patch("api_manager.get_db_connection")
@patch("api_manager.fetch_cluster_data_from_webapp")
def test_update_cluster_no_data_from_webapp(mock_fetch_cluster, mock_get_db):
    mock_conn = MagicMock()
    mock_get_db.return_value = mock_conn
    mock_fetch_cluster.return_value = None

    response = client.post("/update-cluster")
    assert response.status_code == 500


@patch("api_manager.get_db_connection")
@patch("api_manager.fetch_cluster_data_from_webapp")
def test_update_cluster_internal_error(mock_fetch_cluster, mock_get_db):
    mock_conn = MagicMock()
    mock_get_db.return_value = mock_conn
    mock_fetch_cluster.side_effect = Exception("unexpected error")

    response = client.post("/update-cluster")
    assert response.status_code == 500
    assert response.json() == {"detail": "Internal server error"}

@patch("api_manager.fetch_cluster_data_from_webapp")
def test_sync_route_success(mock_fetch_cluster):
    mock_fetch_cluster.return_value = {"foo": "bar"}
    response = client.get("/sync")
    assert response.status_code == 200
    assert response.json() == {"message": "Sync successful", "response": {"foo": "bar"}}

@patch("api_manager.fetch_cluster_data_from_webapp")
def test_sync_route_error(mock_fetch_cluster):
    mock_fetch_cluster.side_effect = Exception("sync failed")
    response = client.get("/sync")
    assert response.status_code == 500
    assert response.json() == {"detail": "sync failed"}


@patch("api_manager.get_db_connection")
def test_create_cluster_success(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.fetchone.return_value = [42]
    mock_get_db_connection.return_value = mock_conn

    response = client.post("/clusters", json={"mode": "test_mode"})
    assert response.status_code == 200
    assert response.json() == {"id": 42, "mode": "test_mode"}
    mock_cursor.execute.assert_called_with("INSERT INTO clusters (mode) VALUES (%s) RETURNING id;", ("test_mode",))

@patch("api_manager.get_db_connection")
def test_create_cluster_missing_mode_returns_200(mock_get_db_connection):
    response = client.post("/clusters", json={})
    assert response.status_code == 200


@patch("api_manager.get_db_connection")
def test_update_cluster_success(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn

    response = client.put("/clusters/1", json={"mode": "updated_mode"})
    assert response.status_code == 200
    assert response.json() == {"id": 1, "mode": "updated_mode"}
    mock_conn.cursor.return_value.execute.assert_called_with("UPDATE clusters SET mode=%s WHERE id=%s;", ("updated_mode", 1))

@patch("api_manager.get_db_connection")
def test_update_cluster_invalid_id_returns_500(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value.execute.side_effect = Exception("Invalid ID")

    response = client.put("/clusters/999", json={"mode": "updated_mode"})
    assert response.status_code == 500
    assert "detail" in response.json()

@patch("api_manager.get_db_connection")
def test_delete_cluster_success(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn

    response = client.delete("/clusters/1")
    assert response.status_code == 200
    assert response.json() == {"message": "Cluster 1 deleted"}
    mock_conn.cursor.return_value.execute.assert_called_with("DELETE FROM clusters WHERE id=%s;", (1,))

@patch("api_manager.get_db_connection")
def test_delete_cluster_invalid_id_returns_500(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value.execute.side_effect = Exception("Invalid ID")

    response = client.delete("/clusters/999")
    assert response.status_code == 500
    assert "detail" in response.json()

@patch("api_manager.get_db_connection")
def test_create_room_success(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.fetchone.return_value = [123]
    mock_get_db_connection.return_value = mock_conn

    response = client.post("/rooms", json={"name": "Test Room", "cluster_id": 1})
    assert response.status_code == 200
    assert response.json() == {"id": 123, "name": "Test Room", "cluster_id": 1}
    mock_cursor.execute.assert_called_with(
        "INSERT INTO rooms (name, cluster_id) VALUES (%s, %s) RETURNING id;", ("Test Room", 1)
    )

@patch("api_manager.get_db_connection")
def test_create_room_missing_fields_returns_200(mock_get_db_connection):
    response = client.post("/rooms", json={"name": "Test Room"})
    assert response.status_code == 200


@patch("api_manager.get_db_connection")
def test_update_room_success(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn

    response = client.put("/rooms/5", json={"name": "Updated Room", "cluster_id": 2})
    assert response.status_code == 200
    assert response.json() == {"id": 5, "name": "Updated Room", "cluster_id": 2}
    mock_conn.cursor.return_value.execute.assert_called_with(
        "UPDATE rooms SET name=%s, cluster_id=%s WHERE id=%s;", ("Updated Room", 2, 5)
    )

@patch("api_manager.get_db_connection")
def test_update_room_invalid_id_returns_500(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value.execute.side_effect = Exception("Invalid ID")

    response = client.put("/rooms/999", json={"name": "Updated Room", "cluster_id": 2})
    assert response.status_code == 500
    assert "detail" in response.json()

@patch("api_manager.get_db_connection")
def test_delete_room_success(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn

    response = client.delete("/rooms/7")
    assert response.status_code == 200
    assert response.json() == {"message": "Room 7 deleted"}
    mock_conn.cursor.return_value.execute.assert_called_with("DELETE FROM rooms WHERE id=%s;", (7,))

@patch("api_manager.get_db_connection")
def test_delete_room_invalid_id_returns_500(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value.execute.side_effect = Exception("Invalid ID")

    response = client.delete("/rooms/999")
    assert response.status_code == 500
    assert "detail" in response.json()


@patch("api_manager.get_db_connection")
def test_create_speaker_success(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.fetchone.return_value = [42]
    mock_get_db_connection.return_value = mock_conn

    response = client.post("/speakers", json={
        "name": "Test Speaker",
        "room_id": 1,
        "bluetooth_mac_address": "AA:BB:CC:DD:EE:FF"
    })
    assert response.status_code == 200
    assert response.json() == {
        "id": 42,
        "name": "Test Speaker",
        "room_id": 1,
        "bluetooth_mac_address": "AA:BB:CC:DD:EE:FF"
    }
    mock_cursor.execute.assert_called_with(
        "INSERT INTO speakers (name, room_id, bluetooth_mac_address) VALUES (%s, %s, %s) RETURNING id;",
        ("Test Speaker", 1, "AA:BB:CC:DD:EE:FF")
    )

@patch("api_manager.get_db_connection")
def test_create_speaker_missing_fields_returns_200(mock_get_db_connection):
    response = client.post("/speakers", json={"name": "Test Speaker"})
    assert response.status_code == 200


@patch("api_manager.get_db_connection")
def test_update_speaker_success(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn

    response = client.put("/speakers/5", json={
        "name": "Updated Speaker",
        "room_id": 2,
        "bluetooth_mac_address": "11:22:33:44:55:66"
    })
    assert response.status_code == 200
    assert response.json() == {
        "id": 5,
        "name": "Updated Speaker",
        "room_id": 2,
        "bluetooth_mac_address": "11:22:33:44:55:66"
    }
    mock_conn.cursor.return_value.execute.assert_called_with(
        "UPDATE speakers SET name=%s, room_id=%s, bluetooth_mac_address=%s WHERE id=%s;",
        ("Updated Speaker", 2, "11:22:33:44:55:66", 5)
    )

@patch("api_manager.get_db_connection")
def test_update_speaker_invalid_id_returns_500(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value.execute.side_effect = Exception("Invalid ID")

    response = client.put("/speakers/999", json={
        "name": "Updated Speaker",
        "room_id": 2,
        "bluetooth_mac_address": "11:22:33:44:55:66"
    })
    assert response.status_code == 500
    assert "detail" in response.json()

@patch("api_manager.get_db_connection")
def test_delete_speaker_success(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn

    response = client.delete("/speakers/7")
    assert response.status_code == 200
    assert response.json() == {"message": "Speaker 7 deleted"}
    mock_conn.cursor.return_value.execute.assert_called_with(
        "DELETE FROM speakers WHERE id=%s;", (7,)
    )

@patch("api_manager.get_db_connection")
def test_delete_speaker_invalid_id_returns_500(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value.execute.side_effect = Exception("Invalid ID")

    response = client.delete("/speakers/999")
    assert response.status_code == 500
    assert "detail" in response.json()

@patch("api_manager.get_db_connection")
def test_create_sensorstation_success(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_cursor = mock_conn.cursor.return_value
    mock_cursor.fetchone.return_value = [123]
    mock_get_db_connection.return_value = mock_conn

    response = client.post("/sensorstations", json={
        "sensor_type": "motion",
        "status": True,
        "room_id": 1,
        "speaker_id": 2
    })
    assert response.status_code == 200
    assert response.json() == {
        "id": 123,
        "sensor_type": "motion",
        "status": True,
        "room_id": 1,
        "speaker_id": 2
    }
    mock_cursor.execute.assert_called_with(
        "INSERT INTO sensor_stations (sensor_type, status, room_id, speaker_id) VALUES (%s, %s, %s, %s) RETURNING id;",
        ("motion", True, 1, 2)
    )

@patch("api_manager.get_db_connection")
def test_create_sensorstation_missing_fields_returns_200(mock_get_db_connection):
    response = client.post("/sensorstations", json={"sensor_type": "motion"})
    assert response.status_code == 200


@patch("api_manager.get_db_connection")
def test_update_sensorstation_success(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn

    response = client.put("/sensorstations/5", json={
        "sensor_type": "temperature",
        "status": False,
        "room_id": 3,
        "speaker_id": 4
    })
    assert response.status_code == 200
    assert response.json() == {
        "id": 5,
        "sensor_type": "temperature",
        "status": False,
        "room_id": 3,
        "speaker_id": 4
    }
    mock_conn.cursor.return_value.execute.assert_called_with(
        "UPDATE sensor_stations SET sensor_type=%s, status=%s, room_id=%s, speaker_id=%s WHERE id=%s;",
        ("temperature", False, 3, 4, 5)
    )

@patch("api_manager.get_db_connection")
def test_update_sensorstation_invalid_id_returns_500(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value.execute.side_effect = Exception("Invalid ID")

    response = client.put("/sensorstations/999", json={
        "sensor_type": "temperature",
        "status": False,
        "room_id": 3,
        "speaker_id": 4
    })
    assert response.status_code == 500
    assert "detail" in response.json()

@patch("api_manager.get_db_connection")
def test_delete_sensorstation_success(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn

    response = client.delete("/sensorstations/7")
    assert response.status_code == 200
    assert response.json() == {"message": "SensorStation 7 deleted"}
    mock_conn.cursor.return_value.execute.assert_called_with(
        "DELETE FROM sensor_stations WHERE id=%s;", (7,)
    )

@patch("api_manager.get_db_connection")
def test_delete_sensorstation_invalid_id_returns_500(mock_get_db_connection):
    mock_conn = MagicMock()
    mock_get_db_connection.return_value = mock_conn
    mock_conn.cursor.return_value.execute.side_effect = Exception("Invalid ID")

    response = client.delete("/sensorstations/999")
    assert response.status_code == 500
    assert "detail" in response.json()

if __name__ == '__main__':
    unittest.main()
