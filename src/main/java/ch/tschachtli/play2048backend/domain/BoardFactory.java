package ch.tschachtli.play2048backend.domain;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.random.RandomGenerator;

// TODO: put into the board class?
@Component
public class BoardFactory {
    private static final int MIN_INITIAL_TILES = 2;
    private static final int MAX_INITIAL_TILES = 8;
    private static final int INITIAL_TILE_VALUE = 2;
    private static final int NUMBER_OF_CELLS = Board.SIZE * Board.SIZE;

    private final RandomGenerator random;

    public BoardFactory(RandomGenerator random) {
        this.random = random;
    }

    public Board createInitialBoard() {
        final int[][] cells = new int[Board.SIZE][Board.SIZE];

        final int initialNumberOfTiles = random.nextInt(MIN_INITIAL_TILES, MAX_INITIAL_TILES + 1);

        final List<Integer> initialTilesPositions = random.ints(0, NUMBER_OF_CELLS)
                .distinct()
                .limit(initialNumberOfTiles)
                .boxed()
                .toList();

        initialTilesPositions
                .forEach(position -> cells[position / Board.SIZE][position % Board.SIZE] = INITIAL_TILE_VALUE);

        return new Board(cells);
    }
}
