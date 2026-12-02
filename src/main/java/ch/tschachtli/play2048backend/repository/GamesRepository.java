package ch.tschachtli.play2048backend.repository;

import ch.tschachtli.play2048backend.domain.Game;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;

@Repository
public class GamesRepository {
    private final Map<UUID, Game> games = new ConcurrentHashMap<>();

    public void save(Game game) {
        games.put(game.id(), game);
    }

    public Game get(final UUID gameId) {
        final Game game = games.get(gameId);
        if (game == null) {
            throw new GameNotFoundException(gameId);
        }
        return game;
    }

    public Game update(final UUID gameId, final UnaryOperator<Game> updateFunction) {
        final Game updated = games.computeIfPresent(gameId, (_, game) -> updateFunction.apply(game));
        if (updated == null) {
            throw new GameNotFoundException(gameId);
        }
        return updated;
    }
}
