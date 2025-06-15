package at.qe.skeleton.dtos.sse;

import at.qe.skeleton.model.PlayType;
import at.qe.skeleton.model.PlaybackActionType;

public record PlaybackStateDTO(
        PlaybackActionType playbackActionType,
        PlayType playType,
        Long targetId
) {}
