package at.qe.skeleton.services;

import at.qe.skeleton.model.Song;
import at.qe.skeleton.repositories.SongRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
public class SongService {

    private final SongRepository songRepository;

    @Autowired
    public SongService(SongRepository songRepository) { this.songRepository = songRepository; }

    public Optional<Song> loadSong(Long id) {
        return songRepository.findById(id);
    }

    public List<Song> getAllSongs() {
        return songRepository.findAll();
    }

    public void deleteSong(Song song) {
        Optional<Song> songOpt = songRepository.findById(song.getId());
        songOpt.ifPresent(s -> songRepository.delete(s));
    }






}
