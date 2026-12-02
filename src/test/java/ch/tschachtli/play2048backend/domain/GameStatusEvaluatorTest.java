package ch.tschachtli.play2048backend.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameStatusEvaluatorTest {
    @Test
    void returnsWonWhenBoardContainsWinningTile() {
        final Board board = new Board(new int[][]{
                {2, 4, 8, 16},
                {32, 64, 128, 256},
                {512, 1024, 2048, 2},
                {4, 8, 16, 32}
        });

        assertEquals(Game.Status.WON, GameStatusEvaluator.evaluate(board));
    }

    @Test
    void returnsLostWhenNoMoveIsPossible() {
        final Board board = new Board(new int[][]{
                {2, 4, 2, 4},
                {4, 2, 4, 2},
                {2, 4, 2, 4},
                {4, 2, 4, 2}
        });

        assertEquals(Game.Status.LOST, GameStatusEvaluator.evaluate(board));
    }

    @Test
    void returnsInProgressWhenMoveIsPossible() {
        final Board board = new Board(new int[][]{
                {2, 4, 2, 4},
                {4, 2, 4, 2},
                {2, 4, 2, 4},
                {4, 2, 4, 0}
        });

        assertEquals(Game.Status.IN_PROGRESS, GameStatusEvaluator.evaluate(board));
    }
}