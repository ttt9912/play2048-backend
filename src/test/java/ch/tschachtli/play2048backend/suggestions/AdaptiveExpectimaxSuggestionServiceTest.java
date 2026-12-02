package ch.tschachtli.play2048backend.suggestions;

import ch.tschachtli.play2048backend.domain.Board;
import ch.tschachtli.play2048backend.domain.Direction;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AdaptiveExpectimaxSuggestionServiceTest {
    private final AdaptiveExpectimaxSuggestionService suggestionService = new AdaptiveExpectimaxSuggestionService();

    @Test
    void suggestsTheOnlyMoveThatChangesTheBoard() {
        Board onlyUpChangesTheBoard = new Board(new int[][]{
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {2, 4, 2, 4}
        });

        final Optional<Direction> result = suggestionService.suggestNextMove(onlyUpChangesTheBoard);
        assertTrue(result.isPresent());
        assertEquals(Direction.UP, result.get());
    }

    @Test
    void takesTheMergeThatReaches2048() {
        Board board = new Board(new int[][]{
                {1024, 1024, 0, 0},
                {2, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        });

        Optional<Direction> result = suggestionService.suggestNextMove(board);
        assertTrue(result.isPresent());
        Direction direction = result.get();
        assertTrue(direction == Direction.LEFT || direction == Direction.RIGHT,
                "expected the winning merge but got " + direction);
    }

    @Test
    void avoidsAMoveThatLosesTheGame() {
        // LEFT fills the board with no merges left, whatever tile spawns.
        // DOWN keeps the game going.
        Board board = new Board(new int[][]{
                {2, 4, 2, 4},
                {4, 2, 4, 2},
                {2, 4, 2, 8},
                {0, 8, 16, 32}
        });

        Optional<Direction> result = suggestionService.suggestNextMove(board);
        assertTrue(result.isPresent());
        assertEquals(Direction.DOWN, result.get());
    }
}