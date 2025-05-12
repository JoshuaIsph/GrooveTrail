package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.mappers.*;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.services.PlaylistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Playlist Controller")
@RestController
@RequestMapping("/api/playlists")
public class PlaylistController {

    private final PlaylistService playlistService;
    private final PlaylistResponseMapper playlistResponseMapper;
    private final PlaylistCreateMapper playlistCreateMapper;
    private final PlaylistUpdateMapper playlistUpdateMapper;

    @Autowired
    public PlaylistController(
            PlaylistService playlistService,
            PlaylistResponseMapper playlistResponseMapper,
            PlaylistCreateMapper playlistCreateMapper,
            PlaylistUpdateMapper playlistUpdateMapper
    ) {
        this.playlistService = playlistService;
        this.playlistResponseMapper = playlistResponseMapper;
        this.playlistCreateMapper = playlistCreateMapper;
        this.playlistUpdateMapper = playlistUpdateMapper;
    }

    @Operation(summary = "Get all playlists", description = "Get all existing playlists.")
    @ApiResponse(responseCode = "200", description = "All playlists returned.")
    @GetMapping
    public ResponseEntity<List<PlaylistResponseDTO>> getAllPlaylists() {
        List<PlaylistResponseDTO> response = playlistService.getAllPlaylists().stream()
                .map(playlistResponseMapper::mapTo)
                .toList();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get playlist by id", description = "Get playlist by ID.")
    @ApiResponse(responseCode = "200", description = "The playlist found.")
    @ApiResponse(responseCode = "404", description = "No playlist found.")
    @GetMapping("/{id}")
    public ResponseEntity<PlaylistResponseDTO> getPlaylistById(@PathVariable Long id) {
        Playlist playlist = playlistService.getPlaylist(id)
                .orElseThrow(() -> new EntityNotFoundException("Playlist with ID " + id + " not found"));
        return ResponseEntity.ok(playlistResponseMapper.mapTo(playlist));
    }

    @Operation(summary = "Create a playlist", description = "Create a new playlist.")
    @ApiResponse(responseCode = "201", description = "Playlist created.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @PostMapping
    public ResponseEntity<PlaylistResponseDTO> createPlaylist(@RequestBody @Valid PlaylistCreateDTO dto) {
        Playlist playlist = playlistCreateMapper.mapFrom(dto);
        playlist = playlistService.savePlaylist(playlist);
        return ResponseEntity.status(HttpStatus.CREATED).body(playlistResponseMapper.mapTo(playlist));
    }

    @Operation(summary = "Add existing song to playlist", description = "Add existing song to playlist.")
    @ApiResponse(responseCode = "201", description = "Song added to playlist.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @PostMapping("/{id}/songs")
    public ResponseEntity<PlaylistResponseDTO> addExistingSongToPlaylist(
            @PathVariable Long id,
            @RequestBody @Valid SongReferenceDTO songReferenceDTO
    ) {
        Playlist playlist = playlistService.addSongToPlaylist(id, songReferenceDTO.songId());
        return ResponseEntity.ok(playlistResponseMapper.mapTo(playlist));
    }

    @Operation(summary = "Update a playlist", description = "Update an existing playlist.")
    @ApiResponse(responseCode = "200", description = "Playlist updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Playlist not found.")
    @PutMapping("/{id}")
    public ResponseEntity<PlaylistResponseDTO> updatePlaylist(@PathVariable Long id, @RequestBody @Valid PlaylistCreateDTO dto) {
        Playlist existing = playlistService.getPlaylist(id)
                .orElseThrow(() -> new EntityNotFoundException("Playlist with ID " + id + " not found"));

        Playlist updated = playlistUpdateMapper.update(existing, dto);
        updated = playlistService.savePlaylist(updated);

        return ResponseEntity.ok(playlistResponseMapper.mapTo(updated));
    }

    @Operation(summary = "Remove existing song from playlist", description = "Remove existing song from playlist.")
    @ApiResponse(responseCode = "201", description = "Song removed from playlist.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @DeleteMapping("/{id}/songs/{songId}")
    public ResponseEntity<PlaylistResponseDTO> removeSongFromPlaylist(@PathVariable Long id, @PathVariable Long songId) {
        Playlist playlist = playlistService.removeSongFromPlaylist(id, songId);
        return ResponseEntity.ok(playlistResponseMapper.mapTo(playlist));
    }


    @Operation(summary = "Delete a playlist", description = "Delete a playlist by ID.")
    @ApiResponse(responseCode = "204", description = "Playlist deleted.")
    @ApiResponse(responseCode = "404", description = "No cluster found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlaylist(@PathVariable Long id) {
        playlistService.deletePlaylist(id);
        return ResponseEntity.noContent().build();
    }
}
