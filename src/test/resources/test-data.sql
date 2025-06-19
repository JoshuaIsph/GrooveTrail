-- Insert users into USERX table
INSERT INTO USERX (ID, ENABLED, FIRST_NAME, LAST_NAME, PASSWORD, USERNAME, CREATE_USER_ID, CREATE_DATE) 
VALUES (1000, TRUE, 'Admin', 'Istrator', 'passwd', 'admin', 1000, '2024-01-01 00:00:00');

INSERT INTO USERX (ID, ENABLED, FIRST_NAME, LAST_NAME, PASSWORD, USERNAME, CREATE_USER_ID, CREATE_DATE) 
VALUES (2000, TRUE, 'Susi', 'Kaufgern', 'passwd', 'user1', 1000, '2024-01-01 00:00:00');

INSERT INTO USERX (ID, ENABLED, FIRST_NAME, LAST_NAME, PASSWORD, USERNAME, CREATE_USER_ID, CREATE_DATE) 
VALUES (3000, TRUE, 'Max', 'Mustermann', 'passwd', 'user2', 1000, '2024-01-01 00:00:00');

INSERT INTO USERX (ID, ENABLED, FIRST_NAME, LAST_NAME, PASSWORD, USERNAME, CREATE_USER_ID, CREATE_DATE) 
VALUES (4000, TRUE, 'Elvis', 'The King', 'passwd', 'elvis', 1000, '2024-01-01 00:00:00');

-- Insert roles into USERX_USERX_ROLE table by looking up the corresponding user ID
INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES) 
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'admin'), 'SYSTEM_ADMIN');

INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES) 
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'admin'), 'NET_USER');

INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES) 
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'user1'), 'NET_ADMIN');

INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES) 
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'user1'), 'NET_USER');

INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES) 
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'user2'), 'NET_USER');

INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES) 
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'elvis'), 'NET_USER');

INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES) 
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'elvis'), 'NET_USER');

INSERT INTO mode_config (eco_timeout, night_start_time, night_end_time, is_eco, is_night_mode)
VALUES  (300, '22:00:00', '08:00:00', false, null),
        (300, '22:00:00', '08:00:00', true, null),
        (300, '22:00:00', '08:00:00', false, null),
        (300, '22:00:00', '08:00:00', true, null),
        (300, '22:00:00', '08:00:00', false, null);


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

INSERT INTO net (name, default_playlist_id, mode_config_id, is_playing)
VALUES ('Home Net', 1,1, false);

INSERT INTO cluster (name, net_id, default_playlist_id, mode_config_id, is_playing)
VALUES ('First Floor', 1, 1, 3, false);

INSERT INTO BUILDING (NAME, DESCRIPTION, ADDRESS, net_id)
VALUES ('My House', 'Building for Testing Purposes','Musterstraße 1, 6020 Innsbruck', 1),
       ('Architecture Building', 'Building at Campus', 'Technik 123, 6020 Innsbruck', 1),
       ('Mensa', 'Building at Campus', 'Technik 456, 6020 Innsbruck', 1);

INSERT INTO room (building_id, name, description , mode_config_id)
VALUES
    (1,'Test Room Name','Test Room Description',2),
    (1,'Living Room','The room where the living is done.',3),
    (1, 'Hallway', 'This is where you get from one room to another.', 4),
    (1, 'Mensa', 'The room where people eat.', 5);

INSERT INTO raspberry (address, cluster_id)
VALUES ('192.168.8.20', 1);

INSERT INTO sensor_station (mac_address, raspberry_id, room_id)
VALUES  ('33:ff:a3:12:f4:a1', 1, 1);

INSERT INTO net_user_roles (net_id, user_id)
VALUES (1,1000),
       (1, 2000);