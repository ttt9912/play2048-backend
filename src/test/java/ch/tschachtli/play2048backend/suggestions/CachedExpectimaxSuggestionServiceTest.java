package ch.tschachtli.play2048backend.suggestions;

import ch.tschachtli.play2048backend.domain.Board;
import ch.tschachtli.play2048backend.domain.BoardMover;
import ch.tschachtli.play2048backend.domain.Direction;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CachedExpectimaxSuggestionServiceTest {
    private final CachedExpectimaxSuggestionService recommender = new CachedExpectimaxSuggestionService();

    @Test
    void suggestsALegalMoveWithoutChangingTheBoard() {
        // Arrange
        final Board board = new Board(new int[][]{
                {2, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        });

        // Act
        final Optional<Direction> suggestion = recommender.suggestNextMove(board);

        // Assert
        assertTrue(suggestion.isPresent());

        final Board moved = BoardMover.move(board, suggestion.orElseThrow());
        assertNotEquals(board, moved);
        assertArrayEquals(new int[][]{
                {2, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        }, board.getCells());
    }

    @Test
    void suggestsMoveThatImmediatelyCreatesWinningTile() {
        // Arrange
        final Board board = new Board(new int[][]{
                {1024, 1024, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        });

        // Act
        final Direction suggestion = recommender.suggestNextMove(board).orElseThrow();

        // Assert
        final Board moved = BoardMover.move(board, suggestion);
        assertTrue(
                java.util.Arrays.stream(moved.getCells())
                        .flatMapToInt(java.util.Arrays::stream)
                        .anyMatch(value -> value >= 2048)
        );
    }

    @Test
    void returnsEmptyWhenNoMoveIsPossible() {
        // Arrange
        final Board board = new Board(new int[][]{
                {2, 4, 2, 4},
                {4, 2, 4, 2},
                {2, 4, 2, 4},
                {4, 2, 4, 2}
        });

        // Act
        final Optional<Direction> suggestion = recommender.suggestNextMove(board);

        // Assert
        assertTrue(suggestion.isEmpty());
    }
}