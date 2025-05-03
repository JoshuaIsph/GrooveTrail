package at.qe.skeleton.model;

import jakarta.persistence.*;
import org.springframework.data.domain.Persistable;

import java.io.Serializable;
import java.util.Objects;

@Entity
public class Song implements Persistable <Long>, Comparable<Song>, Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String artist;

    @Column(nullable = false)
    private double duration;

    @Column(nullable = false)
    private String path;

    @ManyToOne(optional = true)
    @JoinColumn(name = "playlist_id", nullable = true)
    private Playlist playlist;

    //todo: check if optional = true is correct
    @ManyToOne(optional = true)
    @JoinColumn(name = "user_id")
    private Userx userx;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public double getDuration() {
        return duration;
    }

    public void setDuration(double duration) {
        this.duration = duration;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public Playlist getPlaylist() {
        return playlist;
    }

    public void setPlaylist(Playlist playlist) {
        this.playlist = playlist;
    }

    public Userx getUserx() {
        return userx;
    }

    public void setUserx(Userx userx) {
        this.userx = userx;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Song)) return false;

        Song song = (Song) o;

        if (Double.compare(song.duration, duration) != 0) return false;
        if (!id.equals(song.id)) return false;
        if (!name.equals(song.name)) return false;
        if (!artist.equals(song.artist)) return false;
        return path.equals(song.path);
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 59 * hash + Objects.hashCode(this.getId());
        return hash;
    }


    @Override
    public int compareTo(Song o) {
        return this.id.compareTo(o.getId());
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public boolean isNew() {
        return (this.id == null);
    }
}
