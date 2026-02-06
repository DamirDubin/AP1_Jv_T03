package com.example.tictactoe.datasource.repository;

import com.example.tictactoe.datasource.mapper.GameMapper;
import com.example.tictactoe.datasource.model.GameEntity;
import com.example.tictactoe.domain.model.CurrentGame;
import org.springframework.stereotype.Repository;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Реализация репозитория с in-memory хранилищем на основе потокобезопасных коллекций
 */
@Repository
public class GameRepositoryImpl implements GameRepository {

    private final GameMapper mapper;

    // Класс-хранилище: потокобезопасная коллекция ConcurrentHashMap
    private final Map<UUID, GameEntity> gameStorage = new ConcurrentHashMap<>();

    public GameRepositoryImpl(GameMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public CurrentGame save(CurrentGame game) {
        if (game == null) {
            throw new IllegalArgumentException("Game cannot be null");
        }

        // Преобразуем domain модель в entity
        GameEntity entity = mapper.toEntity(game);

        // Сохраняем в хранилище
        gameStorage.put(game.getId(), entity);

        // Возвращаем исходную domain модель
        return game;
    }

    @Override
    public CurrentGame findById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }

        // Получаем entity из хранилища
        GameEntity entity = gameStorage.get(id);

        // Преобразуем обратно в domain модель
        return mapper.toDomain(entity);
    }

    @Override
    public boolean existsById(UUID id) {
        if (id == null) {
            return false;
        }

        return gameStorage.containsKey(id);
    }

    @Override
    public void deleteById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }

        gameStorage.remove(id);
    }
}