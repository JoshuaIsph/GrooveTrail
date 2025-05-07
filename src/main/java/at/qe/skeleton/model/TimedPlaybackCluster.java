package at.qe.skeleton.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.sql.Timestamp;

@Entity
@DiscriminatorValue("TP")
public class TimedPlaybackCluster extends Cluster {

    @Column(nullable = true)
    private Timestamp startTime;

    @Column(nullable = true)
    private Timestamp endTime;

    @ManyToOne(optional = true)
    @JoinColumn(name = "timed_playlist_id", nullable = true)
    private Playlist timedPlaylist;

    public Timestamp getStartTime() {
        return startTime;
    }

    public void setStartTime(Timestamp startTime) {
        this.startTime = startTime;
    }

    public Timestamp getEndTime() {
        return endTime;
    }

    public void setEndTime(Timestamp endTime) {
        this.endTime = endTime;
    }

    public Playlist getTimedPlaylist() {
        return timedPlaylist;
    }

    public void setTimedPlaylist(Playlist timedPlaylist) {
        this.timedPlaylist = timedPlaylist;
    }
}
