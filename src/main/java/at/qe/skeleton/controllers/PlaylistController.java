package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.mappers.PlaylistCreateMapper;
import at.qe.skeleton.mappers.PlaylistResponseMapper;
import at.qe.skeleton.mappers.PlaylistUpdateMapper;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.services.PlaylistService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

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

    @GetMapping
    public ResponseEntity<List<PlaylistResponseDTO>> getAllPlaylists() {
        List<PlaylistResponseDTO> response = playlistService.getAllPlaylists().stream()
                .map(playlistResponseMapper::mapTo)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlaylistResponseDTO> getPlaylistById(@PathVariable Long id) {
        Playlist playlist = playlistService.getPlaylist(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return ResponseEntity.ok(playlistResponseMapper.mapTo(playlist));
    }

    @PostMapping
    public ResponseEntity<PlaylistResponseDTO> createPlaylist(@RequestBody @Valid PlaylistCreateDTO dto) {
        Playlist playlist = playlistCreateMapper.mapFrom(dto);
        playlist = playlistService.savePlaylist(playlist);
        return ResponseEntity.status(HttpStatus.CREATED).body(playlistResponseMapper.mapTo(playlist));
    }

    @PostMapping("/{id}/songs")
    public ResponseEntity<PlaylistResponseDTO> addExistingSongToPlaylist(
            @PathVariable Long id,
            @RequestBody @Valid SongReferenceDTO songReferenceDTO
    ) {
        Playlist playlist = playlistService.addSongToPlaylist(id, songReferenceDTO.songId());
        return ResponseEntity.ok(playlistResponseMapper.mapTo(playlist));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PlaylistResponseDTO> updateNet(@PathVariable Long id, @RequestBody @Valid PlaylistCreateDTO dto) {
        Playlist existing = playlistService.getPlaylist(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Net not found"));

        Playlist updated = playlistUpdateMapper.update(existing, dto);
        updated = playlistService.savePlaylist(updated);

        return ResponseEntity.ok(playlistResponseMapper.mapTo(updated));
    }

    @DeleteMapping("/{id}/songs/{songId}")
    public ResponseEntity<PlaylistResponseDTO> removeSongFromPlaylist(@PathVariable Long id, @PathVariable Long songId) {
        Playlist playlist = playlistService.removeSongFromPlaylist(id, songId);
        return ResponseEntity.ok(playlistResponseMapper.mapTo(playlist));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlaylist(@PathVariable Long id) {
        playlistService.deletePlaylist(id);
        return ResponseEntity.noContent().build();
    }
}
