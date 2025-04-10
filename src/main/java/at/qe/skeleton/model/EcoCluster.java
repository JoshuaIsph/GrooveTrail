package at.qe.skeleton.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public class EcoCluster extends Cluster {
    @Column(nullable = false)
    private int timeoutDuration;

    public int getTimeoutDuration() {
        return timeoutDuration;
    }

    public void setTimeoutDuration(int timeoutDuration) {
        this.timeoutDuration = timeoutDuration;
    }
}
