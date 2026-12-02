package ch.tschachtli.play2048backend.domain;

import org.junit.jupiter.api.Test;

import static ch.tschachtli.play2048backend.domain.Direction.*;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class BoardMoverTest {

    @Test
    void shouldMergeTilesWhenMovingLeft() {
        // Arrange
        final Board board = new Board(new int[][]{
                {0, 2, 2, 4},
                {2, 2, 4, 4},
                {2, 2, 2, 2},
                {0, 0, 0, 0}
        });

        final int[][] expected = {
                {4, 4, 0, 0},
                {4, 8, 0, 0},
                {4, 4, 0, 0},
                {0, 0, 0, 0}
        };

        // Act
        final Board result = BoardMover.move(board, LEFT);

        // Assert
        assertArrayEquals(expected, result.getCells());
    }

    @Test
    void shouldMergeTilesWhenMovingRight() {
        // Arrange
        final Board board = new Board(new int[][]{
                {0, 2, 2, 4},
                {2, 2, 4, 4},
                {2, 2, 2, 2},
                {0, 0, 0, 0}
        });

        final int[][] expected = {
                {0, 0, 4, 4},
                {0, 0, 4, 8},
                {0, 0, 4, 4},
                {0, 0, 0, 0}
        };

        // Act
        final Board result = BoardMover.move(board, RIGHT);

        // Assert
        assertArrayEquals(expected, result.getCells());
    }

    @Test
    void shouldMergeTilesWhenMovingUp() {
        // Arrange
        final Board board = new Board(new int[][]{
                {0, 2, 2, 0},
                {2, 2, 2, 0},
                {2, 4, 2, 0},
                {4, 4, 2, 0}
        });

        final int[][] expected = {
                {4, 4, 4, 0},
                {4, 8, 4, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        };

        // Act
        final Board result = BoardMover.move(board, UP);

        // Assert
        assertArrayEquals(expected, result.getCells());
    }

    @Test
    void shouldMergeTilesWhenMovingDown() {
        // Arrange
        final Board board = new Board(new int[][]{
                {0, 2, 2, 0},
                {2, 2, 2, 0},
                {2, 4, 2, 0},
                {4, 4, 2, 0}
        });

        final int[][] expected = {
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {4, 4, 4, 0},
                {4, 8, 4, 0}
        };

        // Act
        final Board result = BoardMover.move(board, DOWN);

        // Assert
        assertArrayEquals(expected, result.getCells());
    }
}