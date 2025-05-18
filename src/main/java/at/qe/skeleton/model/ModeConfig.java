package at.qe.skeleton.model;

import jakarta.persistence.*;

import java.time.LocalTime;

@Embeddable
public class ModeConfig {

    private Integer ecoTimeout;

    private LocalTime nightStartTime;

    private LocalTime nightEndTime;

    private boolean isEco;

    private boolean isNightMode;

    private boolean isTimedPlayback;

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

    public boolean isTimedPlayback() {
        return isTimedPlayback;
    }

    public void setTimedPlayback(boolean timedPlayback) {
        isTimedPlayback = timedPlayback;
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
