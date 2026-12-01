package ch.tschachtli.play2048backend.mapper;

import ch.tschachtli.play2048backend.api.model.GameDto;
import ch.tschachtli.play2048backend.domain.Board;
import ch.tschachtli.play2048backend.domain.Game;

import java.util.Arrays;
import java.util.List;

public final class GameDtoMapper {

    public static GameDto map(final Game game) {
        return new GameDto(
                game.id(),
                mapBoard(game.board()),
                GameDto.StatusEnum.valueOf(game.status().name())
        );
    }

    private static List<List<Integer>> mapBoard(final Board board) {
        return Arrays.stream(board.getCells())
                .map(row -> Arrays.stream(row)
                        .mapToObj(value -> value == 0 ? null : value)
                        .toList())
                .toList();
    }
}
