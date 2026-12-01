package ch.tschachtli.play2048backend.api;

import ch.tschachtli.play2048backend.api.model.GameDto;
import ch.tschachtli.play2048backend.api.model.MoveRequestDto;
import ch.tschachtli.play2048backend.api.model.SuggestionDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RequestMapping("/api")
@RestController
public class GamesController implements GamesApi{

    @Override
    public ResponseEntity<GameDto> createGame() {
        throw new UnsupportedOperationException("NOT IMPLEMENTED");
    }

    @Override
    public ResponseEntity<SuggestionDto> getSuggestion(UUID gameId) {
        throw new UnsupportedOperationException("NOT IMPLEMENTED");
    }

    @Override
    public ResponseEntity<GameDto> makeMove(UUID gameId, MoveRequestDto moveRequestDto) {
        throw new UnsupportedOperationException("NOT IMPLEMENTED");
    }
}
