package ch.tschachtli.play2048backend.domain;

import java.util.Arrays;

/**
 * Immutable 4×4 game board. Empty cells are 0.
 */
public final class Board {
    static final int SIZE = 4;

    private final int[][] cells;

    Board(int[][] cells) {
        if (cells.length != SIZE || Arrays.stream(cells).anyMatch(row -> row.length != SIZE)) {
            throw new IllegalArgumentException("Board must be " + SIZE + "x" + SIZE);
        }
        this.cells = copy(cells);
    }

    public int[][] getCells() {
        return copy(cells);
    }

    private static int[][] copy(int[][] cells) {
        return Arrays.stream(cells)
                .map(int[]::clone)
                .toArray(int[][]::new);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Board other
                && Arrays.deepEquals(cells, other.cells);
    }

    @Override
    public int hashCode() {
        return Arrays.deepHashCode(cells);
    }

    @Override
    public String toString() {
        return Arrays.deepToString(cells);
    }
}