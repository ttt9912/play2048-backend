package ch.tschachtli.play2048backend.business;

import ch.tschachtli.play2048backend.domain.BoardFactory;
import ch.tschachtli.play2048backend.domain.Game;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
class GamesServiceTest {

    @Mock
    private BoardFactory boardFactory;

    @InjectMocks
    private GamesService service;

    @Test
    void createGameCreatesANewGameInProgress() {
        Game result = service.createGame();

        assertNotNull(result.id());
        assertEquals(Game.Status.IN_PROGRESS, result.status());
    }

}