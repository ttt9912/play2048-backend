package ch.tschachtli.play2048backend.repository;

import java.util.UUID;

public class GameNotFoundException extends RuntimeException {

    public GameNotFoundException(UUID gameId) {
        super("No game with ID " + gameId + " exists.");
    }
}
