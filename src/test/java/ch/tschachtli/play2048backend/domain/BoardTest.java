package ch.tschachtli.play2048backend.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

    @Test
    void keepsTheGivenCells() {
        int[][] cells = {
                {0, 8, 2, 2},
                {4, 2, 0, 2},
                {0, 0, 0, 0},
                {0, 0, 0, 2}
        };

        assertArrayEquals(cells, new Board(cells).getCells());
    }

    @Test
    void changingTheInputArrayDoesNotChangeTheBoard() {
        int[][] cells = new int[4][4];
        Board board = new Board(cells);

        cells[0][0] = 2;

        assertEquals(new Board(new int[4][4]), board);
    }

    @Test
    void changingTheReturnedCellsDoesNotChangeTheBoard() {
        Board board = new Board(new int[4][4]);

        board.getCells()[0][0] = 2;

        assertEquals(new Board(new int[4][4]), board);
    }

    @Test
    void rejectsCellsThatAreNotFourByFour() {
        assertThrows(IllegalArgumentException.class, () -> new Board(new int[3][4]));
        assertThrows(IllegalArgumentException.class, () -> new Board(new int[4][5]));
    }

    @Test
    void boardsWithTheSameValuesAreEqual() {
        Board first = TestBoards.board(
                0, 0, 0, 0,
                0, 0, 4, 0,
                0, 0, 0, 0,
                0, 0, 0, 0);
        Board second = TestBoards.board(
                0, 0, 0, 0,
                0, 0, 4, 0,
                0, 0, 0, 0,
                0, 0, 0, 0);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void boardsWithDifferentValuesAreNotEqual() {
        Board withTile = TestBoards.board(
                0, 0, 0, 0,
                0, 0, 4, 0,
                0, 0, 0, 0,
                0, 0, 0, 0);

        assertNotEquals(new Board(new int[4][4]), withTile);
    }
}