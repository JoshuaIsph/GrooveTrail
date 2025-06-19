package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.PlaylistDTO;
import at.qe.skeleton.mappers.PlaylistMapper;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.services.FavoritePlaylistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;
import java.util.stream.Collectors;

@Tag(name = "Favorite Playlist Controller")
@RestController
@RequestMapping("/api/favorites")
public class FavoritePlaylistController {
    private static final Logger logger = LoggerFactory.getLogger(FavoritePlaylistController.class);

    private final FavoritePlaylistService favoriteService;
    private final PlaylistMapper playlistMapper;

    public FavoritePlaylistController(FavoritePlaylistService favoriteService, PlaylistMapper playlistMapper) {
        this.favoriteService = favoriteService;
        this.playlistMapper = playlistMapper;
    }

    @Operation(summary = "Get all favorite playlists", description = "Get all favorite playlists of the authenticated user.")
    @ApiResponse(responseCode = "200", description = "All favorite playlists returned.")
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

    @Operation(summary = "Add a playlist to favorite playlists", description = "Add a playlist to favorite playlists of the authenticated user.")
    @ApiResponse(responseCode = "200", description = "Playlist added to favorites.")
    @ApiResponse(responseCode = "404", description = "Playlist not found.")
    @PostMapping("/{playlistId}")
    public ResponseEntity<Boolean> addFavorite(@PathVariable Long playlistId) {
        logger.info("POST Adding playlist with ID {} to favorites", playlistId);
        Boolean wasAdded = favoriteService.addFavorite(playlistId);
        logger.debug(wasAdded ? "Added playlist with ID {} to favorites" : "Playlist with ID {} already in favorites", playlistId);
        return ResponseEntity.ok(wasAdded);
    }

    @Operation(summary = "Remove a playlist from favorite playlists", description = "Remove a playlist from favorite playlists of the authenticated user.")
    @ApiResponse(responseCode = "200", description = "Playlist removed from favorites.")
    @ApiResponse(responseCode = "404", description = "Playlist not found.")
    @DeleteMapping("/{playlistId}")
    public ResponseEntity<Boolean> removeFavorite(@PathVariable Long playlistId) {
        logger.info("DELETE Removing playlist with ID {} from favorites", playlistId);
        Boolean wasFavorite = favoriteService.removeFavorite(playlistId);
        logger.debug(wasFavorite ? "Removed playlist with ID {} from favorites" : "Playlist with ID {} not in favorites", playlistId);
        return ResponseEntity.ok(wasFavorite);
    }
}

