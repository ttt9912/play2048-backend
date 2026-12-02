package ch.tschachtli.play2048backend.repository;

import ch.tschachtli.play2048backend.domain.Board;
import ch.tschachtli.play2048backend.domain.Game;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class GamesRepositoryTest {
    private final GamesRepository repository;

    GamesRepositoryTest() {
        this.repository = new GamesRepository();
    }

    @Test
    void getsExistingGame() {
        // Arrange
        final Game game = createGame();
        repository.save(game);

        // Act
        final Game result = repository.get(game.id());

        // Assert
        assertSame(game, result);
    }

    @Test
    void throwsWhenGettingNonexistentGame() {
        // Act & Assert
        assertThrows(
                GameNotFoundException.class,
                () -> repository.get(UUID.randomUUID())
        );
    }

    @Test
    void updatesExistingGame() {
        // Arrange
        final Game game = createGame();
        final Board updatedBoard = new Board(new int[][]{
                {4, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        });
        final Game updatedGame = new Game(
                game.id(),
                updatedBoard,
                Game.Status.IN_PROGRESS
        );

        repository.save(game);

        // Act
        final Game result = repository.update(game.id(), current -> updatedGame);

        // Assert
        assertEquals(updatedGame, result);
        assertSame(updatedGame, repository.update(game.id(), current -> current));
    }

    @Test
    void throwsWhenUpdatingNonexistentGame() {
        // Arrange
        final UUID gameId = UUID.randomUUID();

        // Act & Assert
        assertThrows(
                GameNotFoundException.class,
                () -> repository.update(gameId, game -> game)
        );
    }

    @Test
    void doesNotUpdateGameWhenUpdateFunctionThrows() {
        // Arrange
        final Game game = createGame();
        repository.save(game);

        // Act
        assertThrows(
                IllegalStateException.class,
                () -> repository.update(game.id(), current -> {
                    throw new IllegalStateException();
                })
        );

        // Assert
        assertSame(game, repository.update(game.id(), current -> current));
    }

    private static Game createGame() {
        return new Game(
                UUID.randomUUID(),
                new Board(new int[4][4]),
                Game.Status.IN_PROGRESS
        );
    }
}