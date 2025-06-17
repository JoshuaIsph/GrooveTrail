package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.mappers.*;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.services.PlaylistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Playlist Controller")
@RestController
@RequestMapping("/api/playlists")
public class PlaylistController {
    private static final Logger logger = LoggerFactory.getLogger(PlaylistController.class);

    private final PlaylistService playlistService;
    private final PlaylistMapper playlistResponseMapper;
    private final PlaylistCreateMapper playlistCreateMapper;
    private final PlaylistMapper playlistMapper;
    private final SongMapper songMapper;

    @Autowired
    public PlaylistController(
            PlaylistService playlistService,
            PlaylistMapper playlistResponseMapper,
            PlaylistCreateMapper playlistCreateMapper,
            PlaylistMapper playlistMapper, SongMapper songMapper) {
        this.playlistService = playlistService;
        this.playlistResponseMapper = playlistResponseMapper;
        this.playlistCreateMapper = playlistCreateMapper;
        this.playlistMapper = playlistMapper;
        this.songMapper = songMapper;
    }

    @Operation(summary = "Get all playlists", description = "Get all existing playlists.")
    @ApiResponse(responseCode = "200", description = "All playlists returned.")
    @GetMapping
    public ResponseEntity<List<PlaylistDTO>> getAllPlaylists() {
        logger.info("GET all playlists");
        List<PlaylistDTO> response = playlistService.getAllPlaylists().stream()
                .map(playlistResponseMapper::mapTo)
                .toList();
        logger.debug("Found {} playlists", response.size());
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get playlist by id", description = "Get playlist by ID.")
    @ApiResponse(responseCode = "200", description = "The playlist found.")
    @ApiResponse(responseCode = "404", description = "No playlist found.")
    @GetMapping("/{id}")
    public ResponseEntity<PlaylistDTO> getPlaylistById(@PathVariable Long id) {
        logger.info("GET playlist with id: {}", id);
        Playlist playlist = playlistService.getPlaylist(id);
        logger.debug("Found playlist with id: {}", id);
        return ResponseEntity.ok(playlistResponseMapper.mapTo(playlist));
    }

    @Operation(summary = "Create a playlist", description = "Create a new playlist.")
    @ApiResponse(responseCode = "201", description = "Playlist created.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @PostMapping
    public ResponseEntity<PlaylistDTO> createPlaylist(@RequestBody @Valid PlaylistCreateDTO dto) {
        logger.info("POST Creating a new playlist with name: {}", dto.name());
        Playlist playlist = playlistCreateMapper.mapFrom(dto);
        playlist = playlistService.savePlaylist(playlist);
        logger.debug("Created playlist with id: {}", playlist.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(playlistResponseMapper.mapTo(playlist));
    }

    @Operation(summary = "Add existing song to playlist", description = "Add existing song to playlist.")
    @ApiResponse(responseCode = "201", description = "Song added to playlist.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @PostMapping("/{id}/songs/{songId}")
    public ResponseEntity<PlaylistDTO> addExistingSongToPlaylist(
            @PathVariable Long id,
            @PathVariable Long songId) {
        logger.info("POST Adding song with ID {} to playlist with ID {}", songId, id);
        Playlist playlist = playlistService.addSongToPlaylist(id, songId);
        logger.debug("Added song with ID {} to playlist with ID {}", songId, id);
        return ResponseEntity.ok(playlistResponseMapper.mapTo(playlist));
    }

    @Operation(summary = "Update a playlist", description = "Update an existing playlist.")
    @ApiResponse(responseCode = "200", description = "Playlist updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Playlist not found.")
    @PutMapping("/{id}")
    public ResponseEntity<PlaylistDTO> updatePlaylist(@PathVariable Long id, @RequestBody @Valid PlaylistDTO dto) {
        logger.info("PUT Updating playlist with ID: {}", id);
        Playlist playlist = playlistMapper.mapFrom(dto);
        Playlist updated = playlistService.updatePlaylist(id, playlist);
        logger.debug("Updated playlist with ID: {}", id);
        return ResponseEntity.ok(playlistMapper.mapTo(updated));
    }

    @Operation(summary = "Update songs of a playlist", description = "Update songs of an existing playlist.")
    @ApiResponse(responseCode = "200", description = "Playlist updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Playlist not found.")
    @PutMapping("/{id}/songs")
    public ResponseEntity<PlaylistDTO> updatePlaylistSongs(@PathVariable Long id, @RequestBody @Valid SongIdListDTO dto) {
        logger.info("PUT Updating songs of playlist with ID: {}", id);
        List<Long> songIds = songMapper.mapFromSongIdListDTO(dto);
        Playlist updated = playlistService.updatePlaylistSongs(id, songIds);
        logger.debug("Updated playlist with ID: {}", id);
        return ResponseEntity.ok(playlistMapper.mapTo(updated));
    }

    @Operation(summary = "Remove existing song from playlist", description = "Remove existing song from playlist.")
    @ApiResponse(responseCode = "201", description = "Song removed from playlist.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @DeleteMapping("/{id}/songs/{songId}")
    public ResponseEntity<PlaylistDTO> removeSongFromPlaylist(@PathVariable Long id, @PathVariable Long songId) {
        logger.info("DELETE Removing song with ID {} from playlist with ID {}", songId, id);
        Playlist playlist = playlistService.removeSongFromPlaylist(id, songId);
        logger.debug("Removed song with ID {} from playlist with ID {}", songId, id);
        return ResponseEntity.ok(playlistResponseMapper.mapTo(playlist));
    }

    @Operation(summary = "Delete a playlist", description = "Delete a playlist by ID.")
    @ApiResponse(responseCode = "204", description = "Playlist deleted.")
    @ApiResponse(responseCode = "404", description = "No cluster found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlaylist(@PathVariable Long id) {
        logger.info("DELETE playlist with id: {}", id);
        playlistService.deletePlaylist(id);
        logger.debug("Deleted playlist with id: {}", id);
        return ResponseEntity.noContent().build();
    }
}
