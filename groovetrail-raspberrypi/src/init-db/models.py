from sqlalchemy.orm import declarative_base, relationship
from sqlalchemy import Table, Column, Integer, String, Boolean, Time, ForeignKey


Base = declarative_base()

# Existing Classes (NightMode, EcoMode, DefaultMode, Playlist, Song, Cluster, Room, TimedPlayback)

class NightMode(Base):
    __tablename__ = "nightmodes"

    id = Column(Integer, primary_key=True)
    start_time = Column(Time, nullable=True)
    end_time = Column(Time, nullable=True)
    status = Column(Boolean, default=False)

    room_id = Column(Integer, ForeignKey("rooms.id"), nullable=False)
    room = relationship("Room", back_populates="night_modes")


class EcoMode(Base):
    __tablename__ = "ecomodes"

    id = Column(Integer, primary_key=True)
    status = Column(Boolean, default=False)


class DefaultMode(Base):
    __tablename__ = "defaultmodes"

    id = Column(Integer, primary_key=True)
    status = Column(Boolean, default=True)


playlist_song_association = Table(
    "playlist_song_association",
    Base.metadata,
    Column("playlist_id", ForeignKey("playlists.id"), primary_key=True),
    Column("song_id", ForeignKey("songs.id"), primary_key=True),
)


class Playlist(Base):
    __tablename__ = "playlists"

    id = Column(Integer, primary_key=True)
    name = Column(String, nullable=False)
    default = Column(Integer, nullable=False)
    description = Column(String, nullable=True)
    state = Column(String, nullable=True)

    songs = relationship("Song", secondary=playlist_song_association, back_populates="playlists")
    timed_playbacks = relationship("TimedPlayback", back_populates="playlist", cascade="all, delete-orphan")


class Song(Base):
    __tablename__ = "songs"

    id = Column(Integer, primary_key=True)
    title = Column(String, nullable=False)
    artist = Column(String)
    duration_seconds = Column(Integer)
    file_path = Column(String, nullable=True)  # Add this to store the file path

    playlists = relationship("Playlist", secondary=playlist_song_association, back_populates="songs")

class Cluster(Base):
    __tablename__ = "clusters"

    id = Column(Integer, primary_key=True)
    name = Column(String, nullable=False)
    mode = Column(String, nullable=True)
    rooms = relationship("Room", back_populates="cluster")
    


class Room(Base):
    __tablename__ = "rooms"

    id = Column(Integer, primary_key=True)
    name = Column(String, nullable=False)

    cluster_id = Column(Integer, ForeignKey("clusters.id"))
    cluster = relationship("Cluster", back_populates="rooms")

    night_modes = relationship("NightMode", back_populates="room", cascade="all, delete-orphan")
    timed_playbacks = relationship("TimedPlayback", back_populates="room", cascade="all, delete-orphan")
    speakers = relationship("Speaker", back_populates="room", cascade="all, delete-orphan")
    sensor_stations = relationship("SensorStation", back_populates="room", cascade="all, delete-orphan")


class TimedPlayback(Base):
    __tablename__ = "timedplaybacks"

    id = Column(Integer, primary_key=True)
    start_time = Column(Time, nullable=False)
    end_time = Column(Time, nullable=False)

    room_id = Column(Integer, ForeignKey("rooms.id"), nullable=False)
    room = relationship("Room", back_populates="timed_playbacks")

    playlist_id = Column(Integer, ForeignKey("playlists.id"), nullable=False)
    playlist = relationship("Playlist", back_populates="timed_playbacks")


class Speaker(Base):
    __tablename__ = "speakers"

    id = Column(Integer, primary_key=True)
    name = Column(String, nullable=False)
    bluetooth_mac_address = Column(String, nullable=True)  # Adding bluetooth_mac_address field

    room_id = Column(Integer, ForeignKey("rooms.id"), nullable=True)  # This allows room association to be nullable
    room = relationship("Room", back_populates="speakers")

    sensor_stations = relationship("SensorStation", back_populates="speaker", cascade="all, delete-orphan")


class SensorStation(Base):
    __tablename__ = "sensor_stations"

    id = Column(Integer, primary_key=True)
    sensor_type = Column(String, nullable=False)
    status = Column(Boolean, default=False)

    room_id = Column(Integer, ForeignKey("rooms.id"), nullable=False)
    room = relationship("Room", back_populates="sensor_stations")

    speaker_id = Column(Integer, ForeignKey("speakers.id"), nullable=False)
    speaker = relationship("Speaker", back_populates="sensor_stations")
