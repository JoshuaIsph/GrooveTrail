package at.qe.skeleton.model;

import jakarta.persistence.*;
import org.springframework.data.domain.Persistable;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Entity
public class Room implements Comparable<Room>, Persistable<Long>, Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //TODO: add logic to toggle boolean if planed starttime and endtime occurs
    @Column(nullable = false)
    private boolean nightModeEnabled = false;

    @Column(nullable = false)
    private LocalDateTime nightStartTime;

    @Column(nullable = false)
    private LocalDateTime nightEndTime;

    @ManyToOne(optional = false)
    @JoinColumn(name = "building_id", nullable = false)
    private  Building building;

    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<SensorStation> sensorStations;

    @ManyToOne(optional = false)
    @JoinColumn(name = "raspberry_id", nullable = false)
    private Raspberry raspberry;

    public Raspberry getRaspberry() {
        return raspberry;
    }

    public void setRaspberry(Raspberry raspberry) {
        this.raspberry = raspberry;
    }

    public Building getBuilding() {
        return building;
    }

    public void setBuilding(Building building) {
        this.building = building;
    }

    public Long getId() {
        return id;
    }

    @Override
    public boolean isNew() {
        return this.id == null;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getNightStartTime() {
        return nightStartTime;
    }

    public void setNightStartTime(LocalDateTime nightStartTime) {
        this.nightStartTime = nightStartTime;
    }

    public LocalDateTime getNightEndTime() {
        return nightEndTime;
    }

    public void setNightEndTime(LocalDateTime nightEndTime) {
        this.nightEndTime = nightEndTime;
    }

    public boolean isNightModeEnabled() {
        return nightModeEnabled;
    }

    public void setNightModeEnabled(boolean nightModeEnabled) {
        this.nightModeEnabled = nightModeEnabled;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Room)) return false;
        Room room = (Room) o;
        return Objects.equals(id, room.id) &&
                Objects.equals(nightStartTime, room.nightStartTime) &&
                Objects.equals(nightEndTime, room.nightEndTime);
    }

    @Override
    public int compareTo(Room o) {
        return this.id.compareTo(o.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nightStartTime, nightEndTime);
    }
}
