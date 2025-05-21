ALTER TABLE USERX ALTER COLUMN CREATE_USER_ID DROP NOT NULL;

INSERT INTO USERX (ENABLED, FIRST_NAME, LAST_NAME, PASSWORD, USERNAME, CREATE_USER_ID, CREATE_DATE)
VALUES
    (TRUE, 'Admin', 'Istrator', '{noop}passwd', 'admin', NULL, '2024-01-01 00:00:00'),
    (TRUE, 'Susi', 'Kaufgern', '{noop}passwd', 'user1', NULL, '2024-01-01 00:00:00'),
    (TRUE, 'Max', 'Mustermann', '{noop}passwd', 'user2', NULL, '2024-01-01 00:00:00'),
    (TRUE, 'Elvis', 'The King', '{noop}passwd', 'elvis', NULL, '2024-01-01 00:00:00')
    ON CONFLICT (USERNAME) DO NOTHING;

WITH user_ids AS (
    SELECT USERNAME, ID FROM USERX WHERE USERNAME IN ('admin', 'user1', 'user2', 'elvis')
)

INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES)
SELECT ID, ROLE FROM (
                         VALUES
                             ('admin', 'SYSTEM_ADMIN'),
                             ('admin', 'NET_USER'),
                             ('user1', 'NET_ADMIN'),
                             ('user1', 'NET_USER'),
                             ('user2', 'NET_USER'),
                             ('elvis', 'SYSTEM_ADMIN'),
                             ('elvis', 'NET_USER')
                     ) AS role_map(username, role)
                         JOIN user_ids ON role_map.username = user_ids.USERNAME
    ON CONFLICT DO NOTHING;

UPDATE USERX SET CREATE_USER_ID = (
    SELECT ID FROM USERX WHERE USERNAME = 'admin'
)
WHERE CREATE_USER_ID IS NULL;

ALTER TABLE USERX ALTER COLUMN CREATE_USER_ID SET NOT NULL;

-- ===================================================
-- Testing Nightmode toggle:
-- ===================================================



-- ===================================================
-- Create Playlists for Testing
-- ===================================================

-- Create Playlists only if they don't exist

INSERT INTO playlist (description, name, state, userx_id)
SELECT 'a compilation of familiar piano pieces', 'Piano Pieces', 'PUBLIC', id
FROM userx
WHERE username = 'admin'
  AND NOT EXISTS (SELECT 1 FROM playlist WHERE name = 'Piano Pieces');

INSERT INTO playlist (description, name, state, userx_id)
SELECT 'some random electronic songs', 'Ambient Electronic', 'PUBLIC', id
FROM userx
WHERE username = 'admin'
  AND NOT EXISTS (SELECT 1 FROM playlist WHERE name = 'Ambient Electronic');

-- ===================================================
-- Add Songs with real mp3 file (AFTER playlists exist)
-- ===================================================

INSERT INTO song (artist, duration, name, path, playlist_id)
VALUES
    ('Satie - Gymnopedie No. 1', 187.089000, 'Kevin MacLeod', 'audio/kevin-macleod-erik-satie-gymnopedie-no1.mp3',
     (SELECT id FROM playlist WHERE name = 'Piano Pieces')),
    ('Chopin - Prelude Op. 28 No. 4', 160.574694, 'Paul Cantrell', 'audio/paul-cantrell-frederic-chopin-prelude-op28-no4.mp3',
     (SELECT id FROM playlist WHERE name = 'Piano Pieces')),
    ('Mendelssohn - Venetian Boat Song Op. 30 No. 6', 172.094694, 'Gregor Quendel', 'audio/gregor-quendel-felix-mendelssohn-venetian-boat-song-op30-no6.mp3',
     (SELECT id FROM playlist WHERE name = 'Piano Pieces')),
    ('Feel The Glow', 108.792000, 'Snoozy Beats', 'audio/snoozy-beats-feel-the-glow.mp3',
     (SELECT id FROM playlist WHERE name = 'Ambient Electronic')),
    ('Salt Lake Swerve (chill remix)', 251.145222, 'Amarent', 'audio/amarent-salt-lake-swerve-chill-remix.mp3',
     (SELECT id FROM playlist WHERE name = 'Ambient Electronic')),
    ('I don''t think the moon is supposed to be that big', 166.452245, 'Human Gazpacho', 'audio/human-gazpacho-i-dont-think-the-moon-is-supposed-to-be-that-big.mp3',
     (SELECT id FROM playlist WHERE name = 'Ambient Electronic'))
ON CONFLICT DO NOTHING;

INSERT INTO mode_config (eco_timeout, night_start_time, night_end_time, is_eco, is_night_mode)
VALUES  (300, '22:00:00', '08:00:00', false, false), -- net
        (300, '23:00:00', '07:00:00', false, false), -- cluster
        (300, '23:00:00', '07:00:00', false, false), -- room1
        (300, '23:00:00', '07:00:00', false, false); -- room2

INSERT INTO net (name, default_playlist_id, mode_config_id)
SELECT
    'test net',
    (SELECT id FROM playlist WHERE name = 'Piano Pieces'),
    1;

INSERT INTO timed_playback (name, start_time, end_time, playlist_id, net_id)
VALUES ('Predefined Night Mode',  '22:00:00', '08:00:00', 1, 1),
       ('Predefined Timed Playback', '12:00:00', '13:00:00', 1, 1)
ON CONFLICT DO NOTHING;

-- 2. Create Cluster
INSERT INTO cluster (name, net_id, default_playlist_id, mode_config_id)
SELECT
    'Test EcoCluster',
    (SELECT id FROM net WHERE name = 'test net'),
    (SELECT id FROM playlist WHERE name = 'Piano Pieces'),
    2;

-- Zuerst die Building-Tabelle befüllen (mit address statt name)
INSERT INTO BUILDING (NAME, DESCRIPTION, ADDRESS, net_id)
VALUES ('My House', 'Building for Testing Purposes','Musterstraße 1, 6020 Innsbruck', 1)
ON CONFLICT (ID) DO NOTHING;

-- Dann die Room-Tabelle befüllen


INSERT INTO room (building_id, name, description , mode_config_id)
VALUES
    (
        1,
        'Kitchen',
        'The room where the cooking is done.',
        3
    ),
    (
        1,
        'Living Room',  -- Spätere Startzeit
        'The room where the living is done.',
        4
    )
ON CONFLICT (ID) DO NOTHING;


-- ===================================================
-- Create Playlists for Testing
-- ===================================================

-- Create Playlists only if they don't exist

INSERT INTO playlist (description, name, state, userx_id)
SELECT 'a compilation of familiar piano pieces', 'Piano Pieces', 'PUBLIC', id
FROM userx
WHERE username = 'admin'
  AND NOT EXISTS (SELECT 1 FROM playlist WHERE name = 'Piano Pieces');

INSERT INTO playlist (description, name, state, userx_id)
SELECT 'some random electronic songs', 'Ambient Electronic', 'PUBLIC', id
FROM userx
WHERE username = 'admin'
  AND NOT EXISTS (SELECT 1 FROM playlist WHERE name = 'Ambient Electronic');

-- ===================================================
-- Add Songs with real mp3 file (AFTER playlists exist)
-- ===================================================

INSERT INTO song (artist, duration, name, path, playlist_id)
VALUES
    ('Satie - Gymnopedie No. 1', 187.089000, 'Kevin MacLeod', 'audio/kevin-macleod-erik-satie-gymnopedie-no1.mp3',
     (SELECT id FROM playlist WHERE name = 'Piano Pieces')),
    ('Chopin - Prelude Op. 28 No. 4', 160.574694, 'Paul Cantrell', 'audio/paul-cantrell-frederic-chopin-prelude-op28-no4.mp3',
     (SELECT id FROM playlist WHERE name = 'Piano Pieces')),
    ('Mendelssohn - Venetian Boat Song Op. 30 No. 6', 172.094694, 'Gregor Quendel', 'audio/gregor-quendel-felix-mendelssohn-venetian-boat-song-op30-no6.mp3',
     (SELECT id FROM playlist WHERE name = 'Piano Pieces')),
    ('Feel The Glow', 108.792000, 'Snoozy Beats', 'audio/snoozy-beats-feel-the-glow.mp3',
     (SELECT id FROM playlist WHERE name = 'Ambient Electronic')),
    ('Salt Lake Swerve (chill remix)', 251.145222, 'Amarent', 'audio/amarent-salt-lake-swerve-chill-remix.mp3',
     (SELECT id FROM playlist WHERE name = 'Ambient Electronic')),
    ('I don''t think the moon is supposed to be that big', 166.452245, 'Human Gazpacho', 'audio/human-gazpacho-i-dont-think-the-moon-is-supposed-to-be-that-big.mp3',
     (SELECT id FROM playlist WHERE name = 'Ambient Electronic'))
    ON CONFLICT DO NOTHING;

INSERT INTO mode_config (eco_timeout, night_start_time, night_end_time, is_eco, is_night_mode)
VALUES  (300, '22:00:00', '08:00:00', false, false), -- net 1
        (300, '20:00:00', '06:00:00', true, true), -- net 2
        (300, '19:00:00', '07:00:00', false, false), -- cluster 1 First Floor
        (300, '19:00:00', '07:00:00', true, true), -- cluster 2 Second Floor
        (300, '23:00:00', '07:00:00', false, false), -- cluster 3 Hallways
        (300, '21:00:00', '09:00:00', true, false), -- cluster 4 Lecture Rooms A-C
        (300, '20:00:00', '10:00:00', false, true), -- room 1 Kitchen
        (300, '23:00:00', '05:00:00', false, false), -- room 2 Living Room
        (300, '20:00:00', '06:00:00', true, true), -- room 3 Hallway
        (300, '17:00:00', '06:00:00', false, true); -- room 4 Mensa

INSERT INTO net (name, default_playlist_id, mode_config_id)
VALUES ('Home Net', 1,1),
       ('University', 1, 2);

INSERT INTO timed_playback (name, start_time, end_time, playlist_id, net_id)
VALUES ('Predefined Night Mode',  '22:00:00', '08:00:00', 1, 1),
       ('Predefined Timed Playback', '12:00:00', '13:00:00', 1, 1),
       ('Good Morning', '07:00:00', '07:30:00', 2, 2),
       ('Please Leave the Building', '19:30:00', '20:00:00', 1, 2)
    ON CONFLICT DO NOTHING;

-- 2. Create Cluster
INSERT INTO cluster (name, net_id, default_playlist_id, mode_config_id)
VALUES ('First Floor', 1, 1, 3),
       ('Second Floor', 1, 1, 4),
       ('Hallways', 2, 1, 5),
       ('Lecture Rooms A-C', 2, 2, 6);

-- Zuerst die Building-Tabelle befüllen (mit address statt name)
INSERT INTO BUILDING (NAME, DESCRIPTION, ADDRESS, net_id)
VALUES ('My House', 'Building for Testing Purposes','Musterstraße 1, 6020 Innsbruck', 1),
       ('Architecture Building', 'Building at Campus', 'Technik 123, 6020 Innsbruck', 2),
       ('Mensa', 'Building at Campus', 'Technik 456, 6020 Innsbruck', 2)
    ON CONFLICT (ID) DO NOTHING;

-- Dann die Room-Tabelle befüllen


INSERT INTO room (building_id, name, description , mode_config_id)
VALUES
    (1,'Kitchen','The room where the cooking is done.',7),
    (1,'Living Room','The room where the living is done.',8),
    (2, 'Hallway', 'This is where you get from one room to another.', 9),
    (3, 'Mensa', 'The room where people eat.', 10)
    ON CONFLICT (ID) DO NOTHING;



INSERT INTO raspberry (address, cluster_id)
VALUES ('192.168.0.1', 1),
       ('192.168.0.2', 1),
       ('192.168.1.22', 2),
       ('192.168.1.28', 2)
    ON CONFLICT DO NOTHING;

INSERT INTO sensor_station (mac_address, raspberry_id, room_id)
VALUES  ('33:ff:a3:12:f4:a1', 1, 1),
        ('33:ff:a3:12:f4:a1', 2, 2),
        ('33:ff:a3:12:f4:a1', 3, 3);
INSERT INTO raspberry (address, cluster_id) VALUES ('127.0.0.1', (SELECT id FROM cluster WHERE name = 'Test EcoCluster'))
ON CONFLICT DO NOTHING;
