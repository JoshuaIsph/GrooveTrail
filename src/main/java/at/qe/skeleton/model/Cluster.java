package at.qe.skeleton.model;

import jakarta.persistence.*;
import org.springframework.data.domain.Persistable;
import java.util.List;
import java.util.Objects;
import java.io.Serializable;
import java.util.Set;

@Entity
public class Cluster implements Comparable<Cluster>, Persistable<Long>, Serializable {

    public Cluster() {

    }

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

    @Embedded
    private ModeConfig modeConfig;

    @ManyToOne
    @JoinColumn(name = "current_playlist_id", nullable = true)
    private Playlist currentPlaylist;

    @PrePersist
    public void ensureModeConfig() {
        if (this.modeConfig == null) {
            ModeConfig defaultConfig = new ModeConfig();
            defaultConfig.setActiveMode(ModeType.DEFAULT);
            this.modeConfig = defaultConfig;
        }
    }

    public ModeConfig getModeConfig() {
        return modeConfig;
    }

    public void setModeConfig(ModeConfig modeConfig) {
        this.modeConfig = modeConfig;
    }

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
