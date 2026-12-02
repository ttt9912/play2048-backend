package ch.tschachtli.play2048backend.domain;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.random.RandomGenerator;
import java.util.stream.IntStream;

@Component
public class TileSpawner {
    private static final int EMPTY = 0;

    private final RandomGenerator random;

    public TileSpawner(RandomGenerator random) {
        this.random = random;
    }

    public Board spawnRandomEmptyTile(final Board board) {
        final int[][] cells = board.getCells();
        final List<Integer> emptyPositions = getEmptyPositions(cells);

        if (emptyPositions.isEmpty()) {
            return board;
        }

        final int position = emptyPositions.get(random.nextInt(emptyPositions.size()));
        cells[position / Board.SIZE][position % Board.SIZE] = random.nextBoolean() ? 2 : 4;
        return new Board(cells);
    }

    private static List<Integer> getEmptyPositions(final int[][] cells) {
        return IntStream.range(0, Board.SIZE * Board.SIZE)
                .filter(position -> cells[position / Board.SIZE][position % Board.SIZE] == EMPTY)
                .boxed()
                .toList();
    }
}
