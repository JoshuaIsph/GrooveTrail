package at.qe.skeleton.model;

import jakarta.persistence.*;

import java.sql.Timestamp;

@Entity
@DiscriminatorValue("TIMED")
public class TimedPlaybackNet extends Net{
    @Column(nullable = true)
    private Timestamp startTime;

    @Column(nullable = true)
    private Timestamp endTime;

    @ManyToOne(optional = true)
    @JoinColumn(name = "playlist_id", nullable = true)
    private Playlist playlist;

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

    public Playlist getPlaylist() {
        return playlist;
    }

    public void setPlaylist(Playlist playlist) {
        this.playlist = playlist;
    }

}
