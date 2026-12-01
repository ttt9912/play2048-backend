package ch.tschachtli.play2048backend.domain;

import java.util.UUID;

public record Game(
        UUID id,
        Board board,
        Status status
) {
    public enum Status {
        IN_PROGRESS,
        WON,
        LOST
    }
}
