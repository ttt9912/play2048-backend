package ch.tschachtli.play2048backend.business;

import ch.tschachtli.play2048backend.domain.*;
import ch.tschachtli.play2048backend.repository.GamesRepository;
import ch.tschachtli.play2048backend.suggestions.CachedExpectimaxSuggestionService;
import ch.tschachtli.play2048backend.suggestions.SuggestionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;
import java.util.function.UnaryOperator;

import static ch.tschachtli.play2048backend.domain.Direction.LEFT;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GamesServiceTest {

    @Mock
    private BoardFactory boardFactory;

    @Mock
    private GamesRepository repository;

    @Mock
    private TileSpawner tileSpawner;

    @Mock
    private SuggestionService suggestionService;

    @InjectMocks
    private GamesService gamesService;

    @Test
    void createsAndSavesGame() {
        // Arrange
        final Board board = new Board(new int[][]{
                {2, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        });

        when(boardFactory.createInitialBoard()).thenReturn(board);

        // Act
        final Game result = gamesService.createGame();

        // Assert
        final ArgumentCaptor<Game> gameCaptor = ArgumentCaptor.forClass(Game.class);
        verify(repository).save(gameCaptor.capture());

        final Game savedGame = gameCaptor.getValue();

        assertSame(savedGame, result);
        assertEquals(board, result.board());
        assertEquals(Game.Status.IN_PROGRESS, result.status());
        assertNotNull(result.id());
    }

    @Test
    void movesBoardAndSpawnsNewTile() {
        // Arrange
        final Board originalBoard = new Board(new int[][]{
                {0, 2, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        });

        final Board movedBoard = new Board(new int[][]{
                {2, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        });

        final Game game = new Game(
                UUID.randomUUID(),
                originalBoard,
                Game.Status.IN_PROGRESS
        );

        final Board spawnedBoard = new Board(new int[][]{
                {2, 2, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        });

        stubRepositoryUpdate(game);
        when(tileSpawner.spawnRandomEmptyTile(movedBoard)).thenReturn(spawnedBoard);

        // Act
        final Game result = gamesService.makeMove(game.id(), LEFT);

        // Assert
        assertEquals(spawnedBoard, result.board());
        assertEquals(Game.Status.IN_PROGRESS, result.status());
        verify(tileSpawner).spawnRandomEmptyTile(movedBoard);
    }

    @Test
    void doesNotSpawnTileWhenMoveDoesNotChangeBoard() {
        // Arrange
        final Board board = new Board(new int[][]{
                {2, 0, 0, 0},
                {2, 0, 0, 0},
                {4, 0, 0, 0},
                {8, 0, 0, 0}
        });

        final Game game = new Game(
                UUID.randomUUID(),
                board,
                Game.Status.IN_PROGRESS
        );

        stubRepositoryUpdate(game);

        // Act
        final Game result = gamesService.makeMove(game.id(), LEFT);

        // Assert
        assertSame(game, result);
        verifyNoInteractions(tileSpawner);
    }

    @Test
    void throwsWhenMovingWonGame() {
        // Arrange
        final Game game = createGame(Game.Status.WON);
        stubRepositoryUpdate(game);

        // Act & Assert
        assertThrows(
                GameOverException.class,
                () -> gamesService.makeMove(game.id(), LEFT)
        );

        verifyNoInteractions(tileSpawner);
    }

    @Test
    void throwsWhenMovingLostGame() {
        // Arrange
        final Game game = createGame(Game.Status.LOST);
        stubRepositoryUpdate(game);

        // Act & Assert
        assertThrows(
                GameOverException.class,
                () -> gamesService.makeMove(game.id(), LEFT)
        );

        verifyNoInteractions(tileSpawner);
    }

    @Test
    void suggestsMoveForExistingGameWithoutChangingIt() {
        // Arrange
        final Board board = new Board(new int[][]{
                {2, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        });
        final Game game = new Game(
                UUID.randomUUID(),
                board,
                Game.Status.IN_PROGRESS
        );

        when(repository.get(game.id())).thenReturn(game);
        when(suggestionService.suggestNextMove(board)).thenReturn(Optional.of(LEFT));

        // Act
        final Direction result = gamesService.suggestMove(game.id());

        // Assert
        assertEquals(LEFT, result);
        assertEquals(board, game.board());
        verify(repository).get(game.id());
        verify(repository, never()).update(eq(game.id()), any());
        verifyNoInteractions(tileSpawner);
    }

    @Test
    void throwsWhenRequestingSuggestionForFinishedGame() {
        // Arrange
        final Game game = createGame(Game.Status.WON);
        when(repository.get(game.id())).thenReturn(game);

        // Act & Assert
        assertThrows(
                GameOverException.class,
                () -> gamesService.suggestMove(game.id())
        );

        verifyNoInteractions(suggestionService);
    }

    @Test
    void throwsWhenSuggestionServiceCannotFindLegalMove() {
        // Arrange
        final Game game = createGame(Game.Status.IN_PROGRESS);
        when(repository.get(game.id())).thenReturn(game);
        when(suggestionService.suggestNextMove(game.board())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                GameOverException.class,
                () -> gamesService.suggestMove(game.id())
        );
    }

    private void stubRepositoryUpdate(final Game game) {
        when(repository.update(eq(game.id()), any()))
                .thenAnswer(invocation -> {
                    final UnaryOperator<Game> updateFunction = invocation.getArgument(1);
                    return updateFunction.apply(game);
                });
    }

    private static Game createGame(final Game.Status status) {
        return new Game(
                UUID.randomUUID(),
                new Board(new int[4][4]),
                status
        );
    }
}