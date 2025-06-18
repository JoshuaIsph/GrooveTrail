package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.PlaylistDTO;
import at.qe.skeleton.mappers.PlaylistMapper;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.services.FavoriteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users/{userId}/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;
    private final PlaylistMapper playlistMapper;

    public FavoriteController(FavoriteService favoriteService, PlaylistMapper playlistMapper) {
        this.favoriteService = favoriteService;
        this.playlistMapper = playlistMapper;
    }

    @GetMapping
    public ResponseEntity<Set<PlaylistDTO>> getFavorites(@PathVariable Long userId) {
        Set<Playlist> favorites = favoriteService.getFavorites(userId);
        Set<PlaylistDTO> dtos = favorites.stream()
                .map(playlistMapper::mapTo)
                .collect(Collectors.toSet());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping("/{playlistId}")
    public ResponseEntity<Boolean> addFavorite(@PathVariable Long userId, @PathVariable Long playlistId) {
        Boolean wasAdded = favoriteService.addFavorite(userId, playlistId);
        return ResponseEntity.ok(wasAdded);
    }

    @DeleteMapping("/{playlistId}")
    public ResponseEntity<Boolean> removeFavorite(@PathVariable Long userId, @PathVariable Long playlistId) {
        Boolean wasFavorite = favoriteService.removeFavorite(userId, playlistId);
        return ResponseEntity.ok(wasFavorite);
    }
}

