package at.qe.skeleton.model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;

import java.time.Duration;

@Entity
public class EcoNet extends Net {

    @Column(nullable = false)
    private Duration timeoutDuration;

    public Duration getTimeoutDuration() {
        return timeoutDuration;
    }

    public void setTimeoutDuration(Duration timeoutDuration) {
        this.timeoutDuration = timeoutDuration;
    }


}
