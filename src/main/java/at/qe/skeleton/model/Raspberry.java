package at.qe.skeleton.model;

import jakarta.persistence.*;
import org.springframework.data.domain.Persistable;

import java.io.Serializable;
import java.util.List;

@Entity
public class Raspberry implements Comparable<Raspberry>, Persistable<Long>, Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String address;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cluster_id", nullable = false)
    private Cluster cluster;

    @OneToMany(mappedBy = "raspberry", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<SensorStation> sensorStations;

    @Override
    public Long getId() {
        return id;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String ipAddress) {
        this.address = ipAddress;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Cluster getCluster() {
        return cluster;
    }

    public void setCluster(Cluster cluster) {
        this.cluster = cluster;
    }

    public List<SensorStation> getSensorStations() {
        return sensorStations;
    }

    public void setSensorStations(List<SensorStation> sensorStations) {
        this.sensorStations = sensorStations;
    }

    @Override
    public boolean isNew() {
        return this.id == null;
    }

    @Override
    public int compareTo(Raspberry o) {
        return 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Raspberry))
            return false;
        Raspberry that = (Raspberry) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
