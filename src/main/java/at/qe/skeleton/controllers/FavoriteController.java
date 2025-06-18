package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.PlaylistDTO;
import at.qe.skeleton.mappers.PlaylistMapper;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.services.FavoriteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    private static final Logger logger = LoggerFactory.getLogger(FavoriteController.class);

    private final FavoriteService favoriteService;
    private final PlaylistMapper playlistMapper;

    public FavoriteController(FavoriteService favoriteService, PlaylistMapper playlistMapper) {
        this.favoriteService = favoriteService;
        this.playlistMapper = playlistMapper;
    }

    @GetMapping
    public ResponseEntity<Set<PlaylistDTO>> getFavorites() {
        logger.info("GET all favorites");
        Set<Playlist> favorites = favoriteService.getFavorites();
        Set<PlaylistDTO> dtos = favorites.stream()
                .map(playlistMapper::mapTo)
                .collect(Collectors.toSet());
        logger.debug("Found {} favorites", dtos.size());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping("/{playlistId}")
    public ResponseEntity<Boolean> addFavorite(@PathVariable Long playlistId) {
        logger.info("POST Adding playlist with ID {} to favorites", playlistId);
        Boolean wasAdded = favoriteService.addFavorite(playlistId);
        logger.debug(wasAdded ? "Added playlist with ID {} to favorites" : "Playlist with ID {} already in favorites", playlistId);
        return ResponseEntity.ok(wasAdded);
    }

    @DeleteMapping("/{playlistId}")
    public ResponseEntity<Boolean> removeFavorite(@PathVariable Long playlistId) {
        logger.info("DELETE Removing playlist with ID {} from favorites", playlistId);
        Boolean wasFavorite = favoriteService.removeFavorite(playlistId);
        logger.debug(wasFavorite ? "Removed playlist with ID {} from favorites" : "Playlist with ID {} not in favorites", playlistId);
        return ResponseEntity.ok(wasFavorite);
    }
}

