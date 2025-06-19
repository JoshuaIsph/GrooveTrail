from unittest.mock import patch, MagicMock
from datetime import datetime, timezone
import sys
import os
import pytest
sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), '../src/scheduler')))
from scheduler import app, get_playback_by_id, trigger_playback, stop_playback

client = app.test_client()


@patch("scheduler.psycopg2.connect")
def test_get_playback_by_id_not_found(mock_connect):
    mock_cursor = MagicMock()
    mock_connect.return_value.__enter__.return_value.cursor.return_value.__enter__.return_value = mock_cursor
    mock_cursor.fetchone.return_value = None

    result = get_playback_by_id(999)
    assert result is None

@patch("scheduler.psycopg2.connect", side_effect=Exception("DB error"))
def test_get_playback_by_id_db_error(mock_connect):
    with pytest.raises(Exception):
        get_playback_by_id(1)

@patch("scheduler.requests.post", side_effect=Exception("Network error"))
def test_trigger_playback_network_error(mock_post, capsys):
    trigger_playback(42)
    captured = capsys.readouterr()
    assert "Error starting playback" in captured.out

@patch("scheduler.requests.get", side_effect=Exception("Network error"))
def test_stop_playback_network_error(mock_get, capsys):
    stop_playback(42)
    captured = capsys.readouterr()
    assert "Error stopping playback" in captured.out

@patch("scheduler.psycopg2.connect")
def test_get_playback_by_id_timezone(mock_connect):
    mock_cursor = MagicMock()
    naive_start = datetime(2023, 1, 1, 12, 0)
    naive_end = datetime(2023, 1, 1, 14, 0)
    mock_connect.return_value.__enter__.return_value.cursor.return_value.__enter__.return_value = mock_cursor
    mock_cursor.fetchone.return_value = (naive_start, naive_end, 42)

    result = get_playback_by_id(1)
    assert result[0].tzinfo == timezone.utc
    assert result[1].tzinfo == timezone.utc

@patch("scheduler.psycopg2.connect")
def test_retrieves_playback_by_id(mock_connect):
    mock_cursor = MagicMock()
    mock_connect.return_value.__enter__.return_value.cursor.return_value.__enter__.return_value = mock_cursor
    mock_cursor.fetchone.return_value = (
        datetime(2023, 1, 1, 12, 0, tzinfo=timezone.utc),
        datetime(2023, 1, 1, 14, 0, tzinfo=timezone.utc),
        42,
    )

    result = get_playback_by_id(1)

    assert result == (
        datetime(2023, 1, 1, 12, 0, tzinfo=timezone.utc),
        datetime(2023, 1, 1, 14, 0, tzinfo=timezone.utc),
        42,
    )
    actual_sql = " ".join(mock_cursor.execute.call_args[0][0].split())
    expected_sql = "SELECT start_time, end_time, playlist_id FROM timedplaybacks WHERE id = %s"
    assert actual_sql == expected_sql
    assert mock_cursor.execute.call_args[0][1] == (1,)

@patch("scheduler.requests.post")
def test_triggers_playback_successfully(mock_post):
    mock_post.return_value.status_code = 200
    mock_post.return_value.text = "Success"

    trigger_playback(42)

    mock_post.assert_called_once_with("http://localhost:8000/playlist/42/start")

@patch("scheduler.requests.post")
def test_handles_playback_trigger_failure(mock_post):
    mock_post.return_value.status_code = 500
    mock_post.return_value.text = "Internal Server Error"

    trigger_playback(42)

    mock_post.assert_called_once_with("http://localhost:8000/playlist/42/start")

@patch("scheduler.requests.get")
def test_stops_playback_successfully(mock_get):
    mock_get.return_value.status_code = 200
    mock_get.return_value.text = "Stopped"

    stop_playback(42)

    mock_get.assert_called_once_with("http://localhost:8000/playlist/42/stop")

@patch("scheduler.requests.get")
def test_handles_playback_stop_failure(mock_get):
    mock_get.return_value.status_code = 404
    mock_get.return_value.text = "Not Found"

    stop_playback(42)

    mock_get.assert_called_once_with("http://localhost:8000/playlist/42/stop")

if __name__ == '__main__':
    import unittest
    unittest.main()