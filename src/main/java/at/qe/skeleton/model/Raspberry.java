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

    @Column(nullable = false)
    private int webAppLp;

    @Column(nullable = false)
    private String address;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cluster_id", nullable = false)
    private Cluster cluster;

    public List<SensorStation> getSensorStations() {
        return sensorStations;
    }

    public void setSensorStations(List<SensorStation> sensorStations) {
        this.sensorStations = sensorStations;
    }

    @OneToMany(mappedBy = "raspberry", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<SensorStation> sensorStations;



    private String ipAddress;

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }


    @Override
    public int compareTo(Raspberry o) {
        return 0;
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

    public int getWebAppLp() {
        return webAppLp;
    }

    public void setWebAppLp(int webAppLp) {
        this.webAppLp = webAppLp;
    }

    public Cluster getCluster() {
        return cluster;
    }

    public void setCluster(Cluster cluster) {
        this.cluster = cluster;
    }

    public String getAddress() { return address; }

    public void setAddress(String address) { this.address = address; }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Raspberry)) return false;
        Raspberry that = (Raspberry) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
