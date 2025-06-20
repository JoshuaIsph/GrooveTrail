ALTER TABLE USERX ALTER COLUMN CREATE_USER_ID DROP NOT NULL;

INSERT INTO USERX (ENABLED, FIRST_NAME, LAST_NAME, PASSWORD, USERNAME, CREATE_USER_ID, CREATE_DATE)
VALUES
    (TRUE, 'Raspberry', 'Admin', '{noop}passwd', 'raspi_admin', NULL, '2024-01-01 00:00:00'),
    (TRUE, 'Admin', 'Istrator', '{noop}passwd', 'admin', NULL, '2024-01-01 00:00:00'),
    (TRUE, 'Susi', 'Kaufgern', '{noop}passwd', 'user1', NULL, '2024-01-01 00:00:00'),
    (TRUE, 'Max', 'Mustermann', '{noop}passwd', 'user2', NULL, '2024-01-01 00:00:00'),
    (TRUE, 'Elvis', 'The King', '{noop}passwd', 'elvis', NULL, '2024-01-01 00:00:00')
ON CONFLICT (USERNAME) DO NOTHING;

WITH user_ids AS (
    SELECT USERNAME, ID FROM USERX WHERE USERNAME IN ('raspi_admin', 'admin', 'user1', 'user2', 'elvis')
)

INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES)
SELECT ID, ROLE FROM (
                         VALUES
                             ('raspi_admin', 'SYSTEM_ADMIN'),
                             ('raspi_admin', 'NET_USER'),
                             ('raspi_admin', 'NET_ADMIN'),
                             ('admin', 'SYSTEM_ADMIN'),
                             ('admin', 'NET_ADMIN'),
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

INSERT INTO song (name, duration, artist, path)
SELECT 'Satie - Gymnopedie No. 1', 187, 'Kevin MacLeod', 'audio/kevin-macleod-erik-satie-gymnopedie-no1.mp3'
WHERE NOT EXISTS (
    SELECT 1 FROM song WHERE name = 'Satie - Gymnopedie No. 1'
);

INSERT INTO song (name, duration, artist, path)
SELECT 'Chopin - Prelude Op. 28 No. 4', 160, 'Paul Cantrell', 'audio/paul-cantrell-frederic-chopin-prelude-op28-no4.mp3'
WHERE NOT EXISTS (
    SELECT 1 FROM song WHERE name = 'Chopin - Prelude Op. 28 No. 4'
);

INSERT INTO song (name, duration, artist, path)
SELECT 'Mendelssohn - Venetian Boat Song Op. 30 No. 6', 172, 'Gregor Quendel', 'audio/gregor-quendel-felix-mendelssohn-venetian-boat-song-op30-no6.mp3'
WHERE NOT EXISTS (
    SELECT 1 FROM song WHERE name = 'Mendelssohn - Venetian Boat Song Op. 30 No. 6'
);

INSERT INTO song (name, duration, artist, path)
SELECT 'Feel The Glow', 108, 'Snoozy Beats', 'audio/snoozy-beats-feel-the-glow.mp3'
WHERE NOT EXISTS (
    SELECT 1 FROM song WHERE name = 'Feel The Glow'
);

INSERT INTO song (name, duration, artist, path)
SELECT 'Salt Lake Swerve (chill remix)', 251, 'Amarent', 'audio/amarent-salt-lake-swerve-chill-remix.mp3'
WHERE NOT EXISTS (
    SELECT 1 FROM song WHERE name = 'Salt Lake Swerve (chill remix)'
);

INSERT INTO song (name, duration, artist, path)
SELECT 'I don''t think the moon is supposed to be that big', 166, 'Human Gazpacho', 'audio/human-gazpacho-i-dont-think-the-moon-is-supposed-to-be-that-big.mp3'
WHERE NOT EXISTS (
    SELECT 1 FROM song WHERE name = 'I don''t think the moon is supposed to be that big'
);


INSERT INTO playlist_song (playlist_id, song_id)
VALUES (1, 1),
       (1, 2),
       (1, 3),
       (2,4),
       (2, 5),
       (2, 6);
