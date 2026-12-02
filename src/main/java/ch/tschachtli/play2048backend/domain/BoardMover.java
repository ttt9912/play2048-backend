package ch.tschachtli.play2048backend.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Slides and merges the tiles of a board in a direction.
 * The given board is never changed, every move returns a new board.
 */
public final class BoardMover {

    public static Board move(final Board board, final Direction direction) {
        return switch (direction) {
            case LEFT -> moveLeft(board);
            case RIGHT -> moveRight(board);
            case UP -> moveUp(board);
            case DOWN -> moveDown(board);
        };
    }

    private static Board moveLeft(final Board board) {
        final int[][] updatedCells = new int[Board.SIZE][Board.SIZE];

        for (int row = 0; row < Board.SIZE; row++) {
            final List<Integer> line = board.getRow(row);
            final List<Integer> tiles = removeZeros(line);
            final List<Integer> merged = merge(tiles);

            for (int col = 0; col < merged.size(); col++) {
                updatedCells[row][col] = merged.get(col);
            }
        }
        return new Board(updatedCells);
    }

    private static Board moveRight(final Board board) {
        final int[][] updatedCells = new int[Board.SIZE][Board.SIZE];

        for (int row = 0; row < Board.SIZE; row++) {
            final List<Integer> line = reverse(board.getRow(row));
            final List<Integer> tiles = removeZeros(line);
            final List<Integer> merged = reverse(merge(tiles));

            final int offset = Board.SIZE - merged.size();

            for (int col = 0; col < merged.size(); col++) {
                updatedCells[row][offset + col] = merged.get(col);
            }
        }
        return new Board(updatedCells);
    }

    private static Board moveUp(final Board board) {
        final int[][] updatedCells = new int[Board.SIZE][Board.SIZE];

        for (int col = 0; col < Board.SIZE; col++) {
            final List<Integer> line = board.getColumn(col);
            final List<Integer> tiles = removeZeros(line);
            final List<Integer> merged = merge(tiles);

            for (int row = 0; row < merged.size(); row++) {
                updatedCells[row][col] = merged.get(row);
            }
        }
        return new Board(updatedCells);
    }

    private static Board moveDown(final Board board) {
        final int[][] updatedCells = new int[Board.SIZE][Board.SIZE];

        for (int col = 0; col < Board.SIZE; col++) {
            final List<Integer> line = reverse(board.getColumn(col));
            final List<Integer> tiles = removeZeros(line);
            final List<Integer> merged = reverse(merge(tiles));
            final int offset = Board.SIZE - merged.size();

            for (int row = 0; row < merged.size(); row++) {
                updatedCells[offset + row][col] = merged.get(row);
            }
        }
        return new Board(updatedCells);
    }

    private static List<Integer> removeZeros(final List<Integer> line) {
        return line.stream()
                .filter(n -> n != 0)
                .toList();
    }

    /**
     * Merge adjacent equal values
     */
    private static List<Integer> merge(final List<Integer> tiles) {
        final List<Integer> result = new ArrayList<>();

        for (int i = 0; i < tiles.size(); i++) {
            if (i + 1 < tiles.size() && tiles.get(i).equals(tiles.get(i + 1))) {
                result.add(tiles.get(i) * 2);
                i++; // Skip the next tile because it was merged
            } else {
                result.add(tiles.get(i));
            }
        }
        return List.copyOf(result);
    }

    private static List<Integer> reverse(final List<Integer> list) {
        return IntStream.range(0, list.size())
                .mapToObj(i -> list.get(list.size() - 1 - i))
                .toList();
    }
}
