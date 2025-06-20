package at.qe.skeleton.model;

import jakarta.persistence.*;
import org.springframework.data.domain.Persistable;

import java.time.LocalDateTime;
import java.util.Objects;
import java.io.Serializable;
import java.util.Set;

@Entity
public class Cluster implements Comparable<Cluster>, Persistable<Long>, Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @OneToMany(mappedBy = "cluster", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Raspberry> raspberries;

    @ManyToOne(optional = false)
    @JoinColumn(name = "net_id", nullable = false)
    private Net net;

    @ManyToOne
    @JoinColumn(name = "default_playlist_id", nullable = false)
    private Playlist defaultPlaylist;

    @ManyToOne
    @JoinColumn(name = "current_playlist_id", nullable = true)
    private Playlist currentPlaylist;

    @OneToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, orphanRemoval = false)
    private ModeConfig modeConfig;

    @Column(nullable = false)
    private boolean isPlaying = false;

    @Column
    private Long currentSongId;

    @Column
    private LocalDateTime startTimeStamp;

    @Column
    private LocalDateTime stopTimeStamp;

    @Override
    public int compareTo(Cluster o) {
        return this.id.compareTo(o.getId());
    }

    @Override
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setDefaultPlaylist(Playlist playlist) {
        this.defaultPlaylist = playlist;
    }

    public Playlist getDefaultPlaylist() {
        return defaultPlaylist;
    }

    public void setCurrentPlaylist(Playlist playlist) {
        this.currentPlaylist = playlist;
    }

    public Playlist getCurrentPlaylist() {
        return currentPlaylist;
    }

    @Override
    public boolean isNew() {
        return this.id == null;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Set<Raspberry> getRaspberries() {
        return raspberries;
    }

    public void setRaspberries(Set<Raspberry> raspberries) {
        this.raspberries = raspberries;
    }

    public Net getNet() {
        return net;
    }

    public void setNet(Net net) {
        this.net = net;
    }

    public ModeConfig getModeConfig() {
        return modeConfig;
    }

    public void setModeConfig(ModeConfig modeConfig) {
        this.modeConfig = modeConfig;
    }

    public boolean isPlaying() {
        return isPlaying;
    }

    public void setIsPlaying(boolean playing) {
        isPlaying = playing;
    }

    public Long getCurrentSongId() {
        return currentSongId;
    }

    public void setCurrentSongId(Long currentSongId) {
        this.currentSongId = currentSongId;
    }

    public LocalDateTime getStartTimeStamp() {
        return startTimeStamp;
    }

    public void setStartTimeStamp(LocalDateTime startTimeStamp) {
        this.startTimeStamp = startTimeStamp;
    }

    public LocalDateTime getStopTimeStamp() {
        return stopTimeStamp;
    }

    public void setStopTimeStamp(LocalDateTime stopTimeStamp) {
        this.stopTimeStamp = stopTimeStamp;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }
        if (!(obj instanceof Cluster)) {
            return false;
        }
        final Cluster other = (Cluster) obj;
        return Objects.equals(this.getId(), other.getId());
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 59 * hash + Objects.hashCode(this.getId());
        return hash;
    }
}
