package ch.tschachtli.play2048backend.api;

import ch.tschachtli.play2048backend.api.model.GameDto;
import ch.tschachtli.play2048backend.api.model.MoveRequestDto;
import ch.tschachtli.play2048backend.api.model.SuggestionDto;
import ch.tschachtli.play2048backend.business.GamesService;
import ch.tschachtli.play2048backend.mapper.GameDtoMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RequestMapping("/api")
@RestController
public class GamesController implements GamesApi {
    private final GamesService gamesService;

    public GamesController(GamesService gamesService) {
        this.gamesService = gamesService;
    }

    @Override
    public ResponseEntity<GameDto> createGame() {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(GameDtoMapper.map(gamesService.createGame()));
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
