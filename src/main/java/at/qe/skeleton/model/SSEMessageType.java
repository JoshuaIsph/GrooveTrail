package at.qe.skeleton.model;

public enum SSEMessageType {
    PLAYBACK_STATE,
    NOTIFICATION;

    @Override
    public String toString() {
        return switch (this) {
            case PLAYBACK_STATE -> "playback";
            case NOTIFICATION -> "notification";
        };
    }
}
