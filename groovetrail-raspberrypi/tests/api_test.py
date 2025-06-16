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
if __name__ == '__main__':
    unittest.main()
