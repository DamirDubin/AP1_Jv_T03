package com.example.tictactoe.datasource.mapper;

import com.example.tictactoe.datasource.model.GameEntity;
import com.example.tictactoe.domain.model.CurrentGame;
import com.example.tictactoe.domain.model.GameField;


/**
 * Маппер для преобразования между domain и datasource моделями
 */
public class GameMapper {

    //Преобразует domain модель CurrentGame в datasource модель GameEntity
    public GameEntity toEntity(CurrentGame domainGame) {
        if (domainGame == null) {
            return null;
        }

        GameField gameField = domainGame.getGameField();
        if (gameField == null) {
            throw new IllegalArgumentException("GameField cannot be null");
        }

        int[][] fieldCopy = gameField.getField();

        GameEntity entity = new GameEntity();
        entity.setId(domainGame.getId());
        entity.setSize(gameField.getSize());
        entity.setField(fieldCopy);  // Сеттер сделает еще одну копию
        entity.setCurrentPlayer(domainGame.getCurrentPlayer());

        return entity;
    }

    //Преобразует datasource модель GameEntity в domain модель CurrentGame
    public CurrentGame toDomain(GameEntity entity) {
        if (entity == null) {
            return null;
        }

        // Получаем копию поля через геттер
        int[][] fieldCopy = entity.getField();

        // Создаем GameField с правильным размером
        GameField gameField = new GameField(entity.getSize());
        gameField.setField(fieldCopy);

        // Создаем CurrentGame
        CurrentGame currentGame = new CurrentGame();
        currentGame.setId(entity.getId());
        currentGame.setGameField(gameField);
        currentGame.setCurrentPlayer(entity.getCurrentPlayer());

        return currentGame;
    }
}