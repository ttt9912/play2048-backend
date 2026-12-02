package ch.tschachtli.play2048backend.api;

import ch.tschachtli.play2048backend.api.model.GameDto;
import ch.tschachtli.play2048backend.api.model.MoveRequestDto;
import ch.tschachtli.play2048backend.api.model.SuggestionDto;
import ch.tschachtli.play2048backend.business.GamesService;
import ch.tschachtli.play2048backend.mapper.DirectionMapper;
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
    public ResponseEntity<GameDto> makeMove(final UUID gameId, final MoveRequestDto moveRequestDto) {
        final GameDto result = GameDtoMapper.map(gamesService.makeMove(gameId, DirectionMapper.map(moveRequestDto.getDirection())));
        return ResponseEntity.ok(result);
    }

    @Override
    public ResponseEntity<SuggestionDto> getSuggestion(final UUID gameId) {
        final SuggestionDto suggestion = new SuggestionDto(
                DirectionMapper.map(gamesService.suggestMove(gameId))
        );
        return ResponseEntity.ok(suggestion);    }
}
