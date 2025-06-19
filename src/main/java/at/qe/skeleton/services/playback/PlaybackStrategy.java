package at.qe.skeleton.services.playback;

import at.qe.skeleton.model.Raspberry;
import at.qe.skeleton.model.Userx;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * Strategy interface for different playback scopes.
 * Defines the contract for retrieving target raspberries for playback operations.
 */
public interface PlaybackStrategy {
    
    /**
     * Get the target raspberries for playback operations.
     * 
     * @param id The ID of the entity (cluster or net) to get raspberries for
     * @return List of raspberries to perform playback operations on
     */
    List<Raspberry> getTargetRaspberries(Long id);

    /**
     * Get the net users of the entity
     * @param id the ID of the entity (cluster or net) to get the net members from
     * @return Collection of users that are a member of the entities net
     */
    Collection<Userx> getNetUsers(Long id);

    /**
     * Set the playing state for the entity.
     *
     * @param id The ID of the entity (cluster or net)
     * @param isPlaying The playing state to set
     */
    void setPlayingState(Long id, boolean isPlaying);

    /**
     * Updaate the current playlist for the entity.
     *
     */
    void updateCurrentPlaylist(Long id, Long playlistId);

    /**
     * This Method returns the current Song ID (cluster or net)
     * @param id The ID of the Song
     * @return the ID
     */
    Long getCurrentSongId(Long id);

    /**
     * Update the current song ID for the entity.
     * This method is used to track which song is currently being played.
     * @param id
     * @param songId
     */
    void updateCurrentSongId(Long id, Long songId);

    /**
     * Update the startTimeStamp for the entity.
     * This method is used to track the last playback time.
     * @param id
     * @param timeStamp
     */
    void updateStartTimeStamp(Long id, LocalDateTime timeStamp);

    /**
     * Update the stopTimeStamp for the entity.
     * This method is used to track the last playback time.
     * @param id
     * @param timeStamp
     */
    void updateStopTimeStamp(Long id, LocalDateTime timeStamp);



    /**
     * Get a description of the playback scope.
     * 
     * @return A string describing the playback scope (e.g., "Cluster", "Network")
     */
    String getDescription();
}