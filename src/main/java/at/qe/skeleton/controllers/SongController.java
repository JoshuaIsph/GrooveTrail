package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.SongDTO;
import at.qe.skeleton.mappers.SongMapper;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.services.SongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
}
