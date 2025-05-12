package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.SongDTO;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.mappers.SongMapper;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.services.SongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/songs")
public class SongController {

    private final SongService songService;
    private final SongMapper songMapper;

    @Autowired
    public SongController(SongService songService, SongMapper songMapper) {
        this.songService = songService;
        this.songMapper = songMapper;
    }

    @GetMapping("/{id}")
    public ResponseEntity<SongDTO> getSong(@PathVariable Long id) {
        Optional<Song> existingSong = songService.loadSong(id);
        if(existingSong.isPresent()) {
            return ResponseEntity.ok(songMapper.mapTo(existingSong.get()));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<SongDTO>> getAllSongs() {
        List<Song> songs = songService.getAllSongs();
        List<SongDTO> songDTOs = songs.stream()
                .map(songMapper::mapTo)
                .collect(Collectors.toList());
        return ResponseEntity.ok(songDTOs);
    }

    @GetMapping("/{id}/file")
    public ResponseEntity<Resource> getSongFile(@PathVariable Long id) {
        try {
            Resource resource = songService.getSongFile(id)
                    .orElseThrow(() -> new EntityNotFoundException("Song file with ID " + id + " not found"));

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("audio/mpeg"))
                    .contentLength(resource.contentLength())
                    .body(resource);
        // TODO: handle this more gracefully
        // the resource.contentLength() may throw an IOException
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSong(@PathVariable Long id) {
        Optional<Song> songOpt = songService.loadSong(id);
        if (songOpt.isPresent()) {
            songService.deleteSong(songOpt.get());
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{playlistId}/{userId}/add-to-playlist")
    public ResponseEntity<Void> AddSongsToPlaylist(@PathVariable Long playlistId,
                                                   @PathVariable Long userId,
                                                   @RequestBody List<Long> songIds) {
        songService.addSongsToPlaylist(playlistId, userId, songIds);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{playlistId}/{userId}/remove-from-playlist")
    public ResponseEntity<Void> RemoveSongsFromPlaylist(@PathVariable Long playlistId,
                                                        @PathVariable Long userId,
                                                        @RequestBody List<Long> songIds) {
        songService.removeSongsFromPlaylist(playlistId, userId, songIds);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{userId}/add-favourite")
    public ResponseEntity<Void> AddFavouriteSongs(@RequestBody List<Long> songIds, @PathVariable Long userId) {
        songService.addFavouriteSongs(userId, songIds);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{userId}/remove-favourite")
    public ResponseEntity<Void> RemoveFavouriteSongs(List<Long> songIds, @PathVariable Long userId) {
        songService.removeFavouriteSongs(userId, songIds);
        return ResponseEntity.ok().build();
    }
}
