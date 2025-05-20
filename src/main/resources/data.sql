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

-- Zuerst die Building-Tabelle befüllen (mit address statt name)
INSERT INTO BUILDING (NAME, DESCRIPTION, ADDRESS)
VALUES ('My House', 'Building for Testing Purposes','Musterstraße 1, 6020 Innsbruck')
ON CONFLICT (ID) DO NOTHING;

-- Dann die Room-Tabelle befüllen
    INSERT INTO mode_config (eco_timeout, night_start_time, night_end_time, is_eco, is_night_mode)
        VALUES  (300, '22:00:00', '08:00:00', false, false),
                (300, '23:00:00', '07:00:00', false, false);

INSERT INTO room (building_id, name, description , mode_config_id)
VALUES
    (
        1,
        'Kitchen',
        'The room where the cooking is done.',
        1
    ),
    (
        1,
        'Living Room',  -- Spätere Startzeit
        'The room where the living is done.',
        2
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

INSERT INTO timed_playback (name, start_time, end_time, playlist_id)
VALUES ('Predefined Night Mode',  '22:00:00', '08:00:00', 1),
       ('Predefined Timed Playback', '12:00:00', '13:00:00', 1)
ON CONFLICT DO NOTHING;

WITH new_config AS (
    INSERT INTO mode_config (eco_timeout, night_start_time, night_end_time, is_eco, is_night_mode)
        VALUES (300, '22:00:00', '06:00:00', false, false)
        RETURNING id
)
INSERT INTO net (name, default_playlist_id, mode_config_id)
SELECT
    'test net',
    (SELECT id FROM playlist WHERE name = 'Piano Pieces'),
    id FROM new_config;

-- 1. Create ModeConfig
WITH new_config AS (
    INSERT INTO mode_config (eco_timeout, night_start_time, night_end_time, is_eco, is_night_mode)
        VALUES (300, '22:00:00', '06:00:00', false, false)
        RETURNING id
)

-- 2. Create Cluster
INSERT INTO cluster (name, net_id, default_playlist_id, mode_config_id)
SELECT
    'Test EcoCluster',
    (SELECT id FROM net WHERE name = 'test net'),
    (SELECT id FROM playlist WHERE name = 'Piano Pieces'),
    new_config.id
FROM new_config
WHERE NOT EXISTS (
    SELECT 1 FROM cluster WHERE name = 'Test EcoCluster'
);



INSERT INTO raspberry (address, web_app_lp, cluster_id) VALUES ('127.0.0.1', 1,(SELECT id FROM cluster WHERE name = 'Test EcoCluster'))
ON CONFLICT DO NOTHING;