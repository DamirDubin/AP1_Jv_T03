package com.example.tictactoe.datasource.mapper;

import com.example.tictactoe.datasource.model.GameEntity;
import com.example.tictactoe.domain.model.CurrentGame;
import org.springframework.stereotype.Component;

/**
 * Маппер для преобразования между domain и datasource моделями
 */
@Component
public class GameMapper {

    //Преобразует domain модель CurrentGame в datasource модель GameEntity
    public GameEntity toEntity(CurrentGame domainGame) {
        if (domainGame == null) {
            return null;
        }

        GameEntity entity = new GameEntity();
        entity.setId(domainGame.getId());
        entity.setSize(domainGame.getGameField().getSize());
        entity.setField(domainGame.getGameField().getField());
        entity.setCurrentPlayer(domainGame.getCurrentPlayer());

        return entity;
    }

    //Преобразует datasource модель GameEntity в domain модель CurrentGame
    public CurrentGame toDomain(GameEntity entity) {
        if (entity == null) {
            return null;
        }

        // Создаем игру с правильным размером поля
        CurrentGame domainGame = new CurrentGame(entity.getSize());

        // Устанавливаем поля
        domainGame.setId(entity.getId());
        domainGame.getGameField().setField(entity.getField());
        domainGame.setCurrentPlayer(entity.getCurrentPlayer());

        return domainGame;
    }

    // Копирует поле из одного массива в другой (глубокая копия)
    private int[][] copyField(int[][] source) {
        if (source == null) return null;

        int[][] copy = new int[source.length][];
        for (int i = 0; i < source.length; i++) {
            copy[i] = source[i].clone();
        }
        return copy;
    }
}