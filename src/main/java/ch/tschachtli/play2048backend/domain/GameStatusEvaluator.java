package ch.tschachtli.play2048backend.domain;

import java.util.Arrays;

/**
 * Win is checked before lose.
 */
public final class GameStatusEvaluator {
    private static final int WINNING_TILE = 2048;

    public static Game.Status evaluate(final Board board) {
        if (containsWinningTile(board)) {
            return Game.Status.WON;
        }
        if (noMovePossible(board)) {
            return Game.Status.LOST;
        }
        return Game.Status.IN_PROGRESS;
    }

    private static boolean containsWinningTile(final Board board) {
        return Arrays.stream(board.getCells())
                .flatMapToInt(Arrays::stream)
                .anyMatch(value -> value >= WINNING_TILE);
    }

    private static boolean noMovePossible(final Board board) {
        return Arrays.stream(Direction.values())
                .noneMatch(direction -> canMove(board, direction));
    }

    private static boolean canMove(final Board board, final Direction direction) {
        return !BoardMover.move(board, direction)
                .equals(board);
    }
}
