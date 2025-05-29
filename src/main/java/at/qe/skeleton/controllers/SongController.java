package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.SongDTO;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.mappers.SongMapper;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.services.SongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/songs")
public class SongController {

    private static final Logger logger = LoggerFactory.getLogger(SongController.class);

    private final SongService songService;
    private final SongMapper songMapper;

    @Autowired
    public SongController(SongService songService, SongMapper songMapper) {
        this.songService = songService;
        this.songMapper = songMapper;
    }

    @GetMapping("/{id}")
    public ResponseEntity<SongDTO> getSong(@PathVariable Long id) {
        logger.info("GET song with ID: {}", id);
        Optional<Song> existingSong = songService.loadSong(id);
        if(existingSong.isPresent()) {
            logger.debug("Found song with ID: {}", id);
            return ResponseEntity.ok(songMapper.mapTo(existingSong.get()));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<SongDTO>> getAllSongs() {
        logger.info("GET all songs");
        List<Song> songs = songService.getAllSongs();
        List<SongDTO> songDTOs = songs.stream()
                .map(songMapper::mapTo)
                .collect(Collectors.toList());
        logger.debug("Found {} songs", songDTOs.size());
        return ResponseEntity.ok(songDTOs);
    }

    @GetMapping("/{id}/file")
    public ResponseEntity<Resource> getSongFile(@PathVariable Long id) {
        logger.info("GET song file with ID: {}", id);
        try {
            Resource resource = songService.getSongFile(id)
                    .orElseThrow(() -> new EntityNotFoundException("Song file with ID " + id + " not found"));
            logger.debug("Found song file with ID: {}", id);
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
        logger.info("DELETE song with ID: {}", id);
        Optional<Song> songOpt = songService.loadSong(id);
        if (songOpt.isPresent()) {
            songService.deleteSong(songOpt.get());
            logger.debug("Deleted song with ID: {}", id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{playlistId}/{userId}/add-to-playlist")
    public ResponseEntity<Void> AddSongsToPlaylist(@PathVariable Long playlistId,
                                                   @PathVariable Long userId,
                                                   @RequestBody List<Long> songIds) {
        logger.info("POST Adding songs to playlist with ID: {} for user ID: {}", playlistId, userId);
        songService.addSongsToPlaylist(playlistId, userId, songIds);
        logger.debug("Added songs to playlist with ID: {} for user ID: {}", playlistId, userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{playlistId}/{userId}/remove-from-playlist")
    public ResponseEntity<Void> RemoveSongsFromPlaylist(@PathVariable Long playlistId,
                                                        @PathVariable Long userId,
                                                        @RequestBody List<Long> songIds) {
        logger.info("POST Removing songs from playlist with ID: {} for user ID: {}", playlistId, userId);
        songService.removeSongsFromPlaylist(playlistId, userId, songIds);
        logger.debug("Removed songs from playlist with ID: {} for user ID: {}", playlistId, userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{userId}/add-favourite")
    public ResponseEntity<Void> AddFavouriteSongs(@RequestBody List<Long> songIds, @PathVariable Long userId) {
        logger.info("POST Adding favourite songs for user ID: {}", userId);
        songService.addFavouriteSongs(userId, songIds);
        logger.debug("Added favourite songs for user ID: {}", userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{userId}/remove-favourite")
    public ResponseEntity<Void> RemoveFavouriteSongs(List<Long> songIds, @PathVariable Long userId) {
        logger.info("POST Removing favourite songs for user ID: {}", userId);
        songService.removeFavouriteSongs(userId, songIds);
        logger.debug("Removed favourite songs for user ID: {}", userId);
        return ResponseEntity.ok().build();
    }
}
