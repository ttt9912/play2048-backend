package ch.tschachtli.play2048backend.suggestions;

import ch.tschachtli.play2048backend.domain.Board;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardHeuristicTest {

    @Test
    void prefersLargeTilesLinedUpOverScatteredOnes() {
        Board linedUp = new Board(new int[][]{
                {64, 32, 16, 8},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        });
        Board scattered = new Board(new int[][]{
                {64, 0, 0, 16},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {8, 0, 0, 32}
        });

        assertTrue(BoardHeuristic.score(linedUp) > BoardHeuristic.score(scattered));
    }

    @Test
    void prefersMoreEmptyCells() {
        Board roomy = new Board(new int[][]{
                {8, 4, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        });
        Board crowded = new Board(new int[][]{
                {8, 4, 2, 4},
                {4, 2, 4, 2},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        });

        assertTrue(BoardHeuristic.score(roomy) > BoardHeuristic.score(crowded));
    }

    @Test
    void prefersALargerTopTileWhenEverythingElseIsEqual() {
        Board smaller = new Board(new int[][]{
                {512, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        });
        Board larger = new Board(new int[][]{
                {1024, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        });

        assertTrue(BoardHeuristic.score(larger) > BoardHeuristic.score(smaller));
    }
}
