package ch.tschachtli.play2048backend.domain;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class TileSpawnerTest {
    private final TileSpawner tileSpawner;

    TileSpawnerTest() {
        this.tileSpawner = new TileSpawner(new Random());
    }

    @Test
    void spawnsTileInAnEmptyPosition() {
        // Arrange
        final int[][] cells = {
                {2, 2, 2, 2},
                {2, 2, 2, 2},
                {2, 0, 2, 2},
                {2, 2, 2, 2}
        };
        final Board board = new Board(cells);

        // Act
        final Board result = tileSpawner.spawnRandomEmptyTile(board);

        // Assert
        final int[][] resultCells = result.getCells();

        assertTrue(resultCells[2][1] == 2 || resultCells[2][1] == 4);
        assertNotSame(board, result);
        assertArrayEquals(cells, board.getCells());
    }
}