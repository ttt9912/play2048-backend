package ch.tschachtli.play2048backend.business;

import ch.tschachtli.play2048backend.domain.BoardFactory;
import ch.tschachtli.play2048backend.domain.Game;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class GamesService {
    private final BoardFactory boardFactory;

    public GamesService(BoardFactory boardFactory) {
        this.boardFactory = boardFactory;
    }

    public Game createGame() {
        final Game game = new Game(
                UUID.randomUUID(),
                boardFactory.createInitialBoard(),
                Game.Status.IN_PROGRESS
        );
        return game;
    }

}
