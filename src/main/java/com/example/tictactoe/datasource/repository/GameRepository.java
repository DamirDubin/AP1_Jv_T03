package com.example.tictactoe.datasource.repository;

import com.example.tictactoe.domain.model.CurrentGame;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GameRepository {
    private final Map<UUID, CurrentGame> games = new ConcurrentHashMap<>();

    public void save(CurrentGame game) {
        games.put(game.getId(), game);
    }

    public CurrentGame findById(UUID id) {
        return games.get(id);
    }

    public boolean existsById(UUID id) {
        return games.containsKey(id);
    }

    public void delete(UUID id) {
        games.remove(id);
    }
}