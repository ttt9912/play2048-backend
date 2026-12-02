package ch.tschachtli.play2048backend.suggestions;

import ch.tschachtli.play2048backend.domain.Board;

/**
 * Scores how promising a board is; higher is better.
 *
 * It combines four things good players aim for. All tile values are
 * compared as exponents (2 → 1, 4 → 2, 2048 → 11), so a step from 2 to 4
 * counts as much as a step from 1024 to 2048.
 * <ul>
 *   <li><b>Monotonicity</b>: rows and columns rise or fall steadily,
 *       so large tiles gather on one side and can merge one after another.</li>
 *   <li><b>Smoothness</b>: neighbouring tiles have similar values, so they are close to merging.</li>
 *   <li><b>Empty cells</b>: more room means less risk of getting stuck.</li>
 *   <li><b>Largest tile</b>: progress towards 2048.</li>
 * </ul>
 * The weights were tuned by letting the AI play hundreds of games.
 */
final class BoardHeuristic {

    private static final double MONOTONICITY_WEIGHT = 1.0;
    private static final double SMOOTHNESS_WEIGHT = 0.1;
    private static final double EMPTY_CELLS_WEIGHT = 3.5;
    private static final double LARGEST_TILE_WEIGHT = 0.5;

    private BoardHeuristic() {
    }

    static double score(Board board) {
        final double[][] exponents = exponents(board.getCells());

        return MONOTONICITY_WEIGHT * monotonicity(exponents)
                + SMOOTHNESS_WEIGHT * smoothness(exponents)
                + EMPTY_CELLS_WEIGHT * Math.log(emptyCells(exponents) + 1)
                + LARGEST_TILE_WEIGHT * largestTile(exponents);
    }

    /**
     * For every row and column, how far it is from rising or falling steadily.
     * Takes the better of the two directions, so 0 is perfect and lower is worse.
     */
    private static double monotonicity(double[][] exponents) {
        final int size = exponents.length;
        double total = 0;
        for (int line = 0; line < size; line++) {
            double rowRising = 0;
            double rowFalling = 0;
            double columnRising = 0;
            double columnFalling = 0;
            for (int i = 0; i + 1 < size; i++) {
                final double rowStep = exponents[line][i + 1] - exponents[line][i];
                final double columnStep = exponents[i + 1][line] - exponents[i][line];
                if (rowStep < 0) rowRising += rowStep; else rowFalling -= rowStep;
                if (columnStep < 0) columnRising += columnStep; else columnFalling -= columnStep;
            }
            total += Math.max(rowRising, rowFalling) + Math.max(columnRising, columnFalling);
        }
        return total;
    }

    /** Minus the differences between neighbouring tiles; 0 is perfect and lower is worse. */
    private static double smoothness(double[][] exponents) {
        final int size = exponents.length;
        double total = 0;
        for (int row = 0; row < size; row++) {
            for (int column = 0; column < size; column++) {
                final double value = exponents[row][column];
                if (value == 0) {
                    continue;
                }
                if (column + 1 < size && exponents[row][column + 1] != 0) {
                    total -= Math.abs(value - exponents[row][column + 1]);
                }
                if (row + 1 < size && exponents[row + 1][column] != 0) {
                    total -= Math.abs(value - exponents[row + 1][column]);
                }
            }
        }
        return total;
    }

    private static int emptyCells(double[][] exponents) {
        int count = 0;
        for (double[] row : exponents) {
            for (double value : row) {
                if (value == 0) {
                    count++;
                }
            }
        }
        return count;
    }

    private static double largestTile(double[][] exponents) {
        double max = 0;
        for (double[] row : exponents) {
            for (double value : row) {
                max = Math.max(max, value);
            }
        }
        return max;
    }

    /** Converts tile values to their exponent of 2; empty cells stay 0. */
    private static double[][] exponents(int[][] cells) {
        final double[][] result = new double[cells.length][];
        for (int row = 0; row < cells.length; row++) {
            result[row] = new double[cells[row].length];
            for (int column = 0; column < cells[row].length; column++) {
                final int value = cells[row][column];
                result[row][column] = value == 0 ? 0 : Integer.numberOfTrailingZeros(value);
            }
        }
        return result;
    }
}
