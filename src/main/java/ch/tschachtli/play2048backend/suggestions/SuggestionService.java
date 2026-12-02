package ch.tschachtli.play2048backend.suggestions;

import ch.tschachtli.play2048backend.domain.Board;
import ch.tschachtli.play2048backend.domain.Direction;

import java.util.Optional;

public interface SuggestionService {
    Optional<Direction> suggestNextMove(Board board);
}
