package ch.tschachtli.play2048backend.domain;

public final class TestBoards {

    private TestBoards() {
    }

    /** Builds a board from 16 values, row by row, with 0 for an empty cell. */
    public static Board board(int... values) {
        if (values.length != Board.SIZE * Board.SIZE) {
            throw new IllegalArgumentException("Expected " + Board.SIZE * Board.SIZE + " values but got " + values.length);
        }
        final int[][] cells = new int[Board.SIZE][Board.SIZE];
        for (int position = 0; position < values.length; position++) {
            cells[position / Board.SIZE][position % Board.SIZE] = values[position];
        }
        return new Board(cells);
    }
}
