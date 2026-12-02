package ch.tschachtli.play2048backend.suggestions;

import ch.tschachtli.play2048backend.domain.Board;
import ch.tschachtli.play2048backend.domain.BoardMover;
import ch.tschachtli.play2048backend.domain.Direction;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Recommends a move using Expectimax search.
 * <p>
 * The search models the random tile spawn after each successful move using
 * the same 50/50 distribution as {@link ch.tschachtli.play2048backend.domain.TileSpawner}.
 * <p>
 * Fixed depth 3, with caching of positions already scored.
 */
@Component
@ConditionalOnProperty(name = "app.suggestion.strategy", havingValue = "cached")
public class CachedExpectimaxSuggestionService implements SuggestionService {

    private static final int SEARCH_DEPTH = 3;
    private static final int EMPTY = 0;
    private static final int WINNING_TILE = 2048;

    private static final double WIN_SCORE = 1_000_000;
    private static final double LOSS_SCORE = -1_000_000;

    private static final double EMPTY_WEIGHT = 270;
    private static final double SMOOTHNESS_WEIGHT = 8;
    private static final double MONOTONICITY_WEIGHT = 25;
    private static final double MERGE_WEIGHT = 30;
    private static final double CORNER_WEIGHT = 50;
    private static final double TILE_SUM_WEIGHT = 2;

    @Override
    public Optional<Direction> suggestNextMove(final Board board) {
        final Map<SearchState, Double> maxCache = new HashMap<>();
        final Map<SearchState, Double> chanceCache = new HashMap<>();

        Direction bestDirection = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (Direction direction : Direction.values()) {
            final Board moved = BoardMover.move(board, direction);

            if (moved.equals(board)) {
                continue;
            }

            final double score = chanceNode(
                    moved,
                    SEARCH_DEPTH - 1,
                    maxCache,
                    chanceCache
            );

            if (score > bestScore) {
                bestScore = score;
                bestDirection = direction;
            }
        }

        return Optional.ofNullable(bestDirection);
    }

    /**
     * Player node: choose the legal move with the highest expected value.
     */
    private double maxNode(
            final Board board,
            final int remainingDepth,
            final Map<SearchState, Double> maxCache,
            final Map<SearchState, Double> chanceCache
    ) {
        if (remainingDepth == 0 || containsWinningTile(board)) {
            return evaluate(board);
        }

        final SearchState state = new SearchState(board, remainingDepth);
        final Double cached = maxCache.get(state);
        if (cached != null) {
            return cached;
        }

        double bestScore = Double.NEGATIVE_INFINITY;
        boolean hasLegalMove = false;

        for (Direction direction : Direction.values()) {
            final Board moved = BoardMover.move(board, direction);

            if (moved.equals(board)) {
                continue;
            }

            hasLegalMove = true;
            final double score = chanceNode(
                    moved,
                    remainingDepth - 1,
                    maxCache,
                    chanceCache
            );
            bestScore = Math.max(bestScore, score);
        }

        if (!hasLegalMove) {
            bestScore = evaluate(board);
        }

        maxCache.put(state, bestScore);
        return bestScore;
    }

    /**
     * Chance node: average the best future value over every possible empty
     * position and both possible tile values (2 and 4, each with probability 0.5).
     */
    private double chanceNode(
            final Board board,
            final int remainingDepth,
            final Map<SearchState, Double> maxCache,
            final Map<SearchState, Double> chanceCache
    ) {
        if (containsWinningTile(board)) {
            return evaluate(board);
        }

        final SearchState state = new SearchState(board, remainingDepth);
        final Double cached = chanceCache.get(state);
        if (cached != null) {
            return cached;
        }

        final List<Integer> emptyPositions = getEmptyPositions(board.getCells());

        // A full board can still have merges, so continue with a player node.
        if (emptyPositions.isEmpty()) {
            return maxNode(board, remainingDepth, maxCache, chanceCache);
        }

        double expectedScore = 0;

        for (int position : emptyPositions) {
            final Board withTwo = spawn(board, position, 2);
            final Board withFour = spawn(board, position, 4);

            expectedScore += 0.5 * maxNode(
                    withTwo, remainingDepth, maxCache, chanceCache
            );
            expectedScore += 0.5 * maxNode(
                    withFour, remainingDepth, maxCache, chanceCache
            );
        }

        expectedScore /= emptyPositions.size();
        chanceCache.put(state, expectedScore);
        return expectedScore;
    }

    private static Board spawn(final Board board, final int position, final int value) {
        final int[][] cells = board.getCells();
        cells[position / Board.SIZE][position % Board.SIZE] = value;
        return new Board(cells);
    }

    private static List<Integer> getEmptyPositions(final int[][] cells) {
        final List<Integer> result = new ArrayList<>();

        for (int position = 0; position < Board.SIZE * Board.SIZE; position++) {
            if (cells[position / Board.SIZE][position % Board.SIZE] == EMPTY) {
                result.add(position);
            }
        }

        return result;
    }

    private static boolean containsWinningTile(final Board board) {
        for (int[] row : board.getCells()) {
            for (int value : row) {
                if (value >= WINNING_TILE) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Heuristic board score. Higher scores favour empty space, smooth and
     * monotonic rows/columns, merge opportunities, and keeping the largest
     * tile in a corner.
     */
    private static double evaluate(final Board board) {
        final int[][] cells = board.getCells();

        int emptyCells = 0;
        int maximumTile = 0;
        int maximumRow = -1;
        int maximumColumn = -1;
        double tileSum = 0;
        double smoothness = 0;
        double mergeOpportunities = 0;

        for (int row = 0; row < Board.SIZE; row++) {
            for (int column = 0; column < Board.SIZE; column++) {
                final int value = cells[row][column];

                if (value == EMPTY) {
                    emptyCells++;
                    continue;
                }

                final double logarithm = log2(value);
                tileSum += logarithm;

                if (value > maximumTile) {
                    maximumTile = value;
                    maximumRow = row;
                    maximumColumn = column;
                }

                if (column + 1 < Board.SIZE && cells[row][column + 1] != EMPTY) {
                    final int neighbour = cells[row][column + 1];
                    smoothness -= Math.abs(logarithm - log2(neighbour));
                    if (value == neighbour) {
                        mergeOpportunities++;
                    }
                }

                if (row + 1 < Board.SIZE && cells[row + 1][column] != EMPTY) {
                    final int neighbour = cells[row + 1][column];
                    smoothness -= Math.abs(logarithm - log2(neighbour));
                    if (value == neighbour) {
                        mergeOpportunities++;
                    }
                }
            }
        }

        if (maximumTile >= WINNING_TILE) {
            return WIN_SCORE + log2(maximumTile);
        }

        // A full board with no equal neighbours has no legal move.
        if (emptyCells == 0 && mergeOpportunities == 0) {
            return LOSS_SCORE;
        }

        final double monotonicity = monotonicity(cells);
        final boolean maximumInCorner =
                (maximumRow == 0 || maximumRow == Board.SIZE - 1)
                        && (maximumColumn == 0 || maximumColumn == Board.SIZE - 1);
        final double cornerBonus = maximumInCorner ? log2(maximumTile) * CORNER_WEIGHT : 0;

        return emptyCells * EMPTY_WEIGHT
                + smoothness * SMOOTHNESS_WEIGHT
                + monotonicity * MONOTONICITY_WEIGHT
                + mergeOpportunities * MERGE_WEIGHT
                + cornerBonus
                + tileSum * TILE_SUM_WEIGHT;
    }

    private static double monotonicity(final int[][] cells) {
        double score = 0;

        for (int row = 0; row < Board.SIZE; row++) {
            score += lineMonotonicity(
                    new int[]{cells[row][0], cells[row][1], cells[row][2], cells[row][3]}
            );
        }

        for (int column = 0; column < Board.SIZE; column++) {
            score += lineMonotonicity(new int[]{
                    cells[0][column],
                    cells[1][column],
                    cells[2][column],
                    cells[3][column]
            });
        }

        return score;
    }

    private static double lineMonotonicity(final int[] line) {
        double increasingPenalty = 0;
        double decreasingPenalty = 0;
        int previous = EMPTY;

        for (int value : line) {
            if (value == EMPTY) {
                continue;
            }

            final int current = (int) log2(value);

            if (previous != EMPTY) {
                increasingPenalty += Math.max(0, previous - current);
                decreasingPenalty += Math.max(0, current - previous);
            }

            previous = current;
        }

        return -Math.min(increasingPenalty, decreasingPenalty);
    }

    private static double log2(final int value) {
        return Math.log(value) / Math.log(2);
    }

    private record SearchState(Board board, int depth) {
    }
}
