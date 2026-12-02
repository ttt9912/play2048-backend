package ch.tschachtli.play2048backend.mapper;

import ch.tschachtli.play2048backend.api.model.DirectionDto;
import ch.tschachtli.play2048backend.domain.Direction;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DirectionMapperTest {

    @ParameterizedTest
    @EnumSource(DirectionDto.class)
    void shouldMapDirectionDtoToDirection(DirectionDto directionDto) {
        final Direction result = DirectionMapper.map(directionDto);
        assertEquals(directionDto.name(), result.name());
    }

    @ParameterizedTest
    @EnumSource(Direction.class)
    void shouldMapDirectionToDirectionDto(Direction direction) {
        final DirectionDto result = DirectionMapper.map(direction);
        assertEquals(direction.name(), result.name());
    }
}