package ch.tschachtli.play2048backend.mapper;

import ch.tschachtli.play2048backend.api.model.DirectionDto;
import ch.tschachtli.play2048backend.domain.Direction;

public final class DirectionMapper {

    public static Direction map(DirectionDto directionDto) {
        return Direction.valueOf(directionDto.name());
    }

    public static DirectionDto map(Direction direction) {
        return DirectionDto.valueOf(direction.name());
    }
}
