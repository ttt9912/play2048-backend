package ch.tschachtli.play2048backend.domain;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Immutable 4×4 game board. Empty cells are 0.
 */
public final class Board {
    public static final int SIZE = 4;

    private final int[][] cells;

    public Board(int[][] cells) {
        if (cells.length != SIZE || Arrays.stream(cells).anyMatch(row -> row.length != SIZE)) {
            throw new IllegalArgumentException("Board must be " + SIZE + "x" + SIZE);
        }
        this.cells = copy(cells);
    }

    public int[][] getCells() {
        return copy(cells);
    }

    public List<Integer> getRow(int row) {
        return Arrays.stream(cells[row])
                .boxed()
                .toList();
    }

    public List<Integer> getColumn(int column) {
        return IntStream.range(0, Board.SIZE)
                .mapToObj(row -> cells[row][column])
                .toList();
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

    private static int[][] copy(int[][] cells) {
        return Arrays.stream(cells)
                .map(int[]::clone)
                .toArray(int[][]::new);
    }
}