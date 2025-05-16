package at.qe.skeleton.model;

import jakarta.persistence.*;

import java.util.List;

@Embeddable
public class ModeConfig {
    @Enumerated(EnumType.STRING)
    private ModeType activeMode = ModeType.DEFAULT;

    private Integer ecoTimeout;

    @ManyToOne
    @JoinColumn(name = "night_timeframe_id")
    private Timeframe nightTimeframe;
    @ManyToOne
    @JoinColumn(name = "selected_timed_timeframe_id")
    private Timeframe selectedTimedTimeframe;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "parent_id")
    private List<Timeframe> timedTimeframes;

    public Timeframe getSelectedTimedTimeframe() {
        return selectedTimedTimeframe;
    }
    public void setSelectedTimedTimeframe(Timeframe selectedTimedTimeframe) {
        this.selectedTimedTimeframe = selectedTimedTimeframe;
    }
    public ModeType getActiveMode() {
        return activeMode;
    }
    public void setActiveMode(ModeType activeMode) {
        this.activeMode = activeMode;
    }
    public Integer getEcoTimeout() {
        return ecoTimeout;
    }
    public void setEcoTimeout(Integer ecoTimeout) {
        this.ecoTimeout = ecoTimeout;
    }
    public Timeframe getNightTimeframe() {
        return nightTimeframe;
    }
    public void setNightTimeframe(Timeframe nightTimeframe) {
        this.nightTimeframe = nightTimeframe;
    }
    public List<Timeframe> getTimedTimeframes() {
        return timedTimeframes;
    }
    public void setTimedTimeframes(List<Timeframe> timedTimeframes) {
        this.timedTimeframes = timedTimeframes;
    }
}
