package at.qe.skeleton.model;

import jakarta.persistence.*;

import java.time.LocalTime;
import java.util.Set;

@Entity
public class ModeConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer ecoTimeout;

    private LocalTime nightStartTime;

    private LocalTime nightEndTime;

    private boolean isEco;

    private boolean isNightMode;

    @OneToMany
    private Set<TimedPlayback> assignedTimedPlaybacks;

    public Integer getEcoTimeout() {
        return ecoTimeout;
    }

    public void setEcoTimeout(Integer ecoTimeout) {
        this.ecoTimeout = ecoTimeout;
    }

    public boolean isEco() {
        return isEco;
    }

    public void setEco(boolean eco) {
        isEco = eco;
    }

    public boolean isNightMode() {
        return isNightMode;
    }

    public void setNightMode(boolean nightMode) {
        isNightMode = nightMode;
    }

    public Set<TimedPlayback> getAssignedTimedPlaybacks() {
        return assignedTimedPlaybacks;
    }

    public void setAssignedTimedPlaybacks(Set<TimedPlayback> assignedTimedPlaybacks) {
        this.assignedTimedPlaybacks = assignedTimedPlaybacks;
    }

    public LocalTime getNightStartTime() {
        return nightStartTime;
    }

    public void setNightStartTime(LocalTime nightStarTime) {
        this.nightStartTime = nightStarTime;
    }

    public LocalTime getNightEndTime() {
        return nightEndTime;
    }

    public void setNightEndTime(LocalTime nightEndTime) {
        this.nightEndTime = nightEndTime;
    }
}
