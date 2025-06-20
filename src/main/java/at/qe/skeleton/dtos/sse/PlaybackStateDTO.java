package at.qe.skeleton.dtos.sse;

import at.qe.skeleton.model.PlayType;
import at.qe.skeleton.model.PlaybackActionType;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "PlaybackStateDTO", description = "DTO representing the playback state for SSE stream.")
public record PlaybackStateDTO(
        @Schema(description = "One of the playback action types: START, STOP, SKIP")
        PlaybackActionType playbackActionType,
        @Schema(description = "One of the play (in) types: NET, CLUSTER")
        PlayType playType,
        @Schema(description = "the id of the play type target (net, cluster)")
        Long targetId
) {}
