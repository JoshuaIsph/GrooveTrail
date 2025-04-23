package at.qe.skeleton.model;


import jakarta.persistence.*;
import org.springframework.data.domain.Persistable;
import java.util.List;
import java.io.Serializable;

@Entity
public class Cluster implements Comparable<Cluster>, Persistable<Long>, Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @OneToMany(mappedBy = "cluster", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Raspberry> raspberries;

    @ManyToOne(optional = false)
    @JoinColumn(name = "net_id", nullable = false)
    private Net net;

    @ManyToOne
    @JoinColumn(name = "playlist_id", nullable = false)
    private Playlist playlist;


    @Override
    public int compareTo(Cluster o) {
        return 0;
    }

    @Override
    public Long getId() {
        return id;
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

    public List<Raspberry> getRaspberries() {
        return raspberries;
    }

    public void setRaspberries(List<Raspberry> raspberries) {
        this.raspberries = raspberries;
    }

    public Net getNet() {
        return net;
    }

    public void setNet(Net net) {
        this.net = net;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cluster)) return false;
        Cluster cluster = (Cluster) o;
        return id.equals(cluster.id) && name.equals(cluster.name);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
