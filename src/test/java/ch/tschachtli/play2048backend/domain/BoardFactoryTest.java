package ch.tschachtli.play2048backend.domain;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardFactoryTest {

    private final BoardFactory boardFactory;

    BoardFactoryTest() {
        this.boardFactory = new BoardFactory(new Random());
    }

    @Test
    void returnsACreateInitialBoardEachTime() {
        assertNotSame(boardFactory.createInitialBoard(), boardFactory.createInitialBoard());
    }

    @Test
    void createInitialBoardHasBetweenTwoAndEightTiles() {
        int numberOfTiles = getTiles(boardFactory.createInitialBoard()).size();

        assertTrue(numberOfTiles >= 2 && numberOfTiles <= 8, "expected 2 to 8 tiles but got " + numberOfTiles);
    }

    @Test
    void everyTileOnACreateInitialBoardIsATwo() {
        List<Integer> tiles = getTiles(boardFactory.createInitialBoard());

        assertTrue(tiles.stream().allMatch(value -> value == 2),
                "expected only 2s but got " + tiles);
    }

    private static List<Integer> getTiles(Board board) {
        return Arrays.stream(board.getCells())
                .flatMapToInt(Arrays::stream)
                .filter(value -> value != 0)
                .boxed()
                .toList();
    }
}