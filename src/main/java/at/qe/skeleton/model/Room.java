package at.qe.skeleton.model;

import jakarta.persistence.*;
import org.springframework.data.domain.Persistable;

import java.io.Serializable;
import java.util.Objects;

@Entity
public class Room implements Comparable<Room>, Persistable<Long>, Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = true)
    private String description;

    @ManyToOne(optional = false)
    @JoinColumn(name = "building_id", nullable = false)
    private Building building;

    @OneToOne(mappedBy = "room", cascade = CascadeType.ALL, orphanRemoval = true, optional = true)
    private SensorStation sensorStation;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private ModeConfig modeConfig;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Building getBuilding() {
        return building;
    }

    public void setBuilding(Building building) {
        this.building = building;
    }

    public SensorStation getSensorStation() {
        return sensorStation;
    }

    public void setSensorStation(SensorStation sensorStation) {
        this.sensorStation = sensorStation;
    }

    public ModeConfig getModeConfig() {
        return modeConfig;
    }

    public void setModeConfig(ModeConfig modeConfig) {
        this.modeConfig = modeConfig;
    }

    @Override
    public boolean isNew() {
        return this.id == null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Room))
            return false;
        Room room = (Room) o;
        return Objects.equals(id, room.id);
    }

    @Override
    public int compareTo(Room o) {
        return this.id.compareTo(o.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, description, building, sensorStation, modeConfig);
    }
}
