package ch.tschachtli.play2048backend.business;

import ch.tschachtli.play2048backend.domain.Game;

import java.util.UUID;

public class GameOverException extends RuntimeException {
    public GameOverException(UUID gameId, Game.Status status) {
        super("Game " + gameId + " is " + status + " and accepts no more moves.");
    }
}