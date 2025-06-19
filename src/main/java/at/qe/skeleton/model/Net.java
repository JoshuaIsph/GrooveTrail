package at.qe.skeleton.model;

import jakarta.persistence.*;
import org.springframework.data.domain.Persistable;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Entity
public class Net implements Comparable<Net>, Persistable<Long>, Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @OneToMany(mappedBy = "net", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Cluster> clusters;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "mode_config_id", nullable = false)
    private ModeConfig modeConfig;

    @ManyToOne
    @JoinColumn(name = "default_playlist_id", nullable = false)
    private Playlist defaultPlaylist;

    @ManyToOne
    @JoinColumn(name = "current_playlist_id", nullable = true)
    private Playlist currentPlaylist;

    @ManyToMany
    @JoinTable(name = "net_user_roles", joinColumns = @JoinColumn(name = "net_id"), inverseJoinColumns = @JoinColumn(name = "user_id"))
    private Set<Userx> members;

    @Column(nullable = false)
    private boolean isPlaying = false;

    @Column
    private Long currentSongId;

    @Column
    private LocalDateTime startTimeStamp;

    @Column
    private LocalDateTime stopTimeStamp;


    @Override
    public int compareTo(Net o) {
        return this.id.compareTo(o.getId());
    }

    @Override
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public List<Cluster> getClusters() {
        return clusters;
    }

    public void setClusters(List<Cluster> clusters) {
        this.clusters = clusters;
    }

    public ModeConfig getModeConfig() {
        return modeConfig;
    }

    public void setModeConfig(ModeConfig modeConfig) {
        this.modeConfig = modeConfig;
    }

    public Set<Userx> getMembers() {
        return members;
    }

    public void setMembers(Set<Userx> members) {
        this.members = members;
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

    public void setIsPlaying(boolean isPlaying) {
        this.isPlaying = isPlaying;
    }

    public boolean isPlaying() {
        return isPlaying;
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
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Net))
            return false;
        Net net = (Net) o;
        return id.equals(net.id) && name.equals(net.name);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(id, name);
    }
}
