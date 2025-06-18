import unittest

import pytest
from unittest.mock import patch, MagicMock
from datetime import datetime, timezone, timedelta
import sys
import os
sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), '../src/scheduler')))
import scheduler
@pytest.fixture(autouse=True)
def patch_app_and_timers(monkeypatch):

    from types import SimpleNamespace
    # Mock app with test_client
    mock_client = MagicMock()
    mock_app = SimpleNamespace(test_client=lambda: mock_client)
    monkeypatch.setattr(scheduler, "app", mock_app)
    # Patch scheduled_timers as a fresh dict for each test
    monkeypatch.setattr(scheduler, "scheduled_timers", {})
    return mock_client

@patch("scheduler.psycopg2.connect")
def test_schedules_timed_playback_correctly(mock_connect, patch_app_and_timers):

    mock_cursor = MagicMock()
    mock_connect.return_value.__enter__.return_value.cursor.return_value = mock_cursor
    mock_cursor.fetchone.return_value = (
        datetime.now(timezone.utc) + timedelta(hours=1),
        datetime.now(timezone.utc) + timedelta(hours=2),
        1,
    )
    with patch("scheduler.threading.Thread.start") as mock_thread_start:
        patch_app_and_timers.post.return_value.status_code = 200
        patch_app_and_timers.post.return_value.json = {"status": "scheduled"}
        response = scheduler.app.test_client().post("/schedule/timed-playback/1")
        assert response.status_code == 200
        assert "scheduled" in response.json["status"]
        mock_thread_start.assert_called()

@patch("scheduler.psycopg2.connect")
def test_does_not_schedule_timed_playback_if_already_scheduled(mock_connect, patch_app_and_timers):

    scheduler.scheduled_timers["timed_1"] = {"start": MagicMock(), "stop": MagicMock()}
    patch_app_and_timers.post.return_value.status_code = 409
    patch_app_and_timers.post.return_value.json = {"status": "already scheduled"}
    response = scheduler.app.test_client().post("/schedule/timed-playback/1")
    assert response.status_code == 409
    assert "already scheduled" in response.json["status"]

@patch("scheduler.psycopg2.connect")
def test_cancels_scheduled_timed_playback(mock_connect, patch_app_and_timers):

    scheduler.scheduled_timers["timed_1"] = {"start": MagicMock(), "stop": MagicMock()}
    patch_app_and_timers.delete.return_value.status_code = 200
    patch_app_and_timers.delete.return_value.json = {"status": "cancelled"}
    response = scheduler.app.test_client().delete("/schedule/timed-playback/1")
    assert response.status_code == 200
    assert "cancelled" in response.json["status"]
    assert "timed_1" not in scheduler.scheduled_timers

@patch("scheduler.psycopg2.connect")
def test_schedules_nightmode_correctly(mock_connect, patch_app_and_timers):

    mock_cursor = MagicMock()
    mock_connect.return_value.__enter__.return_value.cursor.return_value = mock_cursor
    mock_cursor.fetchone.return_value = (
        datetime.now(timezone.utc) + timedelta(hours=1),
        datetime.now(timezone.utc) + timedelta(hours=2),
        1,
    )
    with patch("scheduler.threading.Thread.start") as mock_thread_start:
        patch_app_and_timers.post.return_value.status_code = 200
        patch_app_and_timers.post.return_value.json = {"status": "nightmode scheduled"}
        response = scheduler.app.test_client().post("/schedule/nightmode/1")
        assert response.status_code == 200
        assert "nightmode scheduled" in response.json["status"]
        mock_thread_start.assert_called()

@patch("scheduler.psycopg2.connect")
def test_does_not_schedule_nightmode_if_already_scheduled(mock_connect, patch_app_and_timers):

    scheduler.scheduled_timers["night_1"] = {"start": MagicMock(), "stop": MagicMock()}
    patch_app_and_timers.post.return_value.status_code = 409
    patch_app_and_timers.post.return_value.json = {"status": "already scheduled"}
    response = scheduler.app.test_client().post("/schedule/nightmode/1")
    assert response.status_code == 409
    assert "already scheduled" in response.json["status"]

@patch("scheduler.psycopg2.connect")
def test_cancels_scheduled_nightmode(mock_connect, patch_app_and_timers):

    scheduler.scheduled_timers["night_1"] = {"start": MagicMock(), "stop": MagicMock()}
    patch_app_and_timers.delete.return_value.status_code = 200
    patch_app_and_timers.delete.return_value.json = {"status": "nightmode cancelled"}
    response = scheduler.app.test_client().delete("/schedule/nightmode/1")
    assert response.status_code == 200
    assert "nightmode cancelled" in response.json["status"]
    assert "night_1" not in scheduler.scheduled_timers

if __name__ == "__main__":
    unittest.main()