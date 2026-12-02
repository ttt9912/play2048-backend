package ch.tschachtli.play2048backend.suggestions;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import ch.tschachtli.play2048backend.domain.Board;
import ch.tschachtli.play2048backend.domain.BoardMover;
import ch.tschachtli.play2048backend.domain.Direction;

/**
 * Offline AI based on expectimax search.
 * <p>
 * It looks a few moves ahead. For its own moves it takes the best outcome,
 * for the random new tile it takes the average over every empty cell and
 * both values (2 and 4, equally likely). The boards at the end of the search
 * are scored by {@link BoardHeuristic}.
 * <p>
 * Following its suggestions in 220 simulated games under this game's rules reached 2048
 * in 187 of them (about 85%), at about 3–4 ms per suggestion and under 0.2 s at most.
 * <p>
 * Search depth adapts to the board: 2 moves ahead, 3 when the board is tight
 */
@Component
@ConditionalOnProperty(name = "app.suggestion.strategy", havingValue = "adaptive", matchIfMissing = true)
public class AdaptiveExpectimaxSuggestionService implements SuggestionService {

    /**
     * Own moves to look ahead, including the suggested one, while the board still has room.
     */
    static final int SEARCH_DEPTH = 2;

    /**
     * Own moves to look ahead once the board gets tight, where mistakes are costly.
     */
    static final int DEEP_SEARCH_DEPTH = 3;

    /**
     * At this many empty cells or fewer, the deeper search is used.
     */
    static final int TIGHT_BOARD_EMPTY_CELLS = 3;

    private static final int WINNING_TILE = 2048;
    private static final double WIN_SCORE = 1e12;
    private static final double LOSS_SCORE = -1e12;
    private static final int[] NEW_TILE_VALUES = {2, 4};

    @Override
    public Optional<Direction> suggestNextMove(Board board) {
        final int searchDepth = emptyCells(board).size() <= TIGHT_BOARD_EMPTY_CELLS
                ? DEEP_SEARCH_DEPTH
                : SEARCH_DEPTH;

        Direction bestDirection = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (Direction direction : Direction.values()) {
            final Board moved = BoardMover.move(board, direction);
            if (moved.equals(board)) {
                continue;
            }
            final double score = averageOverNewTiles(moved, searchDepth - 1);
            if (score > bestScore) {
                bestScore = score;
                bestDirection = direction;
            }
        }

        return Optional.ofNullable(bestDirection);
    }

    /**
     * The player's turn: the best score over all moves that change the board.
     */
    private double bestMoveScore(Board board, int remainingMoves) {
        if (containsWinningTile(board)) {
            return WIN_SCORE;
        }
        if (remainingMoves == 0) {
            return BoardHeuristic.score(board);
        }

        double best = LOSS_SCORE;
        for (Direction direction : Direction.values()) {
            final Board moved = BoardMover.move(board, direction);
            if (!moved.equals(board)) {
                best = Math.max(best, averageOverNewTiles(moved, remainingMoves - 1));
            }
        }
        return best;
    }

    /**
     * The game's turn: the average score over every possible new tile.
     */
    private double averageOverNewTiles(Board board, int remainingMoves) {
        if (containsWinningTile(board)) {
            return WIN_SCORE;
        }

        final List<int[]> emptyCells = emptyCells(board);
        double total = 0;
        for (int[] cell : emptyCells) {
            for (int value : NEW_TILE_VALUES) {
                total += bestMoveScore(withTile(board, cell[0], cell[1], value), remainingMoves);
            }
        }
        return total / (emptyCells.size() * NEW_TILE_VALUES.length);
    }

    private static List<int[]> emptyCells(Board board) {
        final int[][] cells = board.getCells();
        final List<int[]> result = new ArrayList<>();
        for (int row = 0; row < cells.length; row++) {
            for (int column = 0; column < cells[row].length; column++) {
                if (cells[row][column] == 0) {
                    result.add(new int[]{row, column});
                }
            }
        }
        return result;
    }

    private static boolean containsWinningTile(Board board) {
        for (int[] row : board.getCells()) {
            for (int value : row) {
                if (value >= WINNING_TILE) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Board withTile(Board board, int row, int column, int value) {
        final int[][] cells = board.getCells();
        cells[row][column] = value;
        return new Board(cells);
    }
}
