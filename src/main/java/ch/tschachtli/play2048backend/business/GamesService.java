package ch.tschachtli.play2048backend.business;

import ch.tschachtli.play2048backend.domain.*;
import ch.tschachtli.play2048backend.repository.GamesRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class GamesService {
    private final BoardFactory boardFactory;
    private final GamesRepository repository;
    private final TileSpawner tileSpawner;

    public GamesService(final BoardFactory boardFactory,
                        final GamesRepository repository,
                        final TileSpawner tileSpawner) {
        this.boardFactory = boardFactory;
        this.repository = repository;
        this.tileSpawner = tileSpawner;
    }

    public Game createGame() {
        final Game game = new Game(
                UUID.randomUUID(),
                boardFactory.createInitialBoard(),
                Game.Status.IN_PROGRESS
        );
        repository.save(game);
        return game;
    }

    public Game makeMove(final UUID gameId, final Direction direction) {
        return repository.update(gameId, game -> {
            if (game.status() != Game.Status.IN_PROGRESS) {
                throw new GameOverException(game.id(), game.status());
            }

            final Board moved = BoardMover.move(game.board(), direction);

            if (moved.equals(game.board())) {
                return game;
            }

            final Board withNewTile = tileSpawner.spawnRandomEmptyTile(moved);
            final Game.Status status = GameStatusEvaluator.evaluate(withNewTile);
            return new Game(game.id(), withNewTile, status);
        });
    }

}
