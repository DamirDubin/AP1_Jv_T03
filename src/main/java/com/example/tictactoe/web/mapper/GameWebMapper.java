package com.example.tictactoe.web.mapper;

import com.example.tictactoe.domain.model.CurrentGame;
import com.example.tictactoe.domain.model.GameField;
import com.example.tictactoe.web.model.CurrentGameModel;
import com.example.tictactoe.web.model.GameFieldModel;
import org.springframework.stereotype.Component;

@Component
public class GameWebMapper {

    /**
     * Преобразует доменную модель CurrentGame в веб-модель CurrentGameModel
     */
    public CurrentGameModel toWebModel(CurrentGame domainGame) {
        if (domainGame == null) return null;

        CurrentGameModel webModel = new CurrentGameModel();
        webModel.setGameId(domainGame.getId());
        webModel.setGameField(toWebModel(domainGame.getGameField()));
        webModel.setCurrentPlayer(domainGame.getCurrentPlayer());
        webModel.setStatus(determineGameStatus(domainGame));

        return webModel;
    }

    /**
     * Преобразует веб-модель CurrentGameModel в доменную модель CurrentGame
     */
    public CurrentGame toDomainModel(CurrentGameModel webModel) {
        if (webModel == null) return null;

        CurrentGame domainGame = new CurrentGame();
        domainGame.setId(webModel.getGameId());
        domainGame.setGameField(toDomainModel(webModel.getGameField()));
        domainGame.setCurrentPlayer(webModel.getCurrentPlayer());

        return domainGame;
    }

    /**
     * Преобразует доменную модель GameField в веб-модель GameFieldModel
     */
    public GameFieldModel toWebModel(GameField domainField) {
        if (domainField == null) return null;

        return new GameFieldModel(copyField(domainField.getField()));
    }

    /**
     * Преобразует веб-модель GameFieldModel в доменную модель GameField
     */
    public GameField toDomainModel(GameFieldModel webField) {
        if (webField == null) return null;

        GameField domainField = new GameField(3);
        domainField.setField(copyField(webField.getField()));
        return domainField;
    }

    /**
     * Определяет статус игры
     */
    private String determineGameStatus(CurrentGame domainGame) {
        GameField field = domainGame.getGameField();

        if (field.checkWin(1)) {
            return "PLAYER_WIN";
        } else if (field.checkWin(2)) {
            return "COMPUTER_WIN";
        } else if (field.isDraw()) {
            return "DRAW";
        } else {
            return "IN_PROGRESS";
        }
    }

    /**
     * Вспомогательный метод для копирования двумерного массива
     */
    private int[][] copyField(int[][] source) {
        if (source == null) return null;

        int[][] copy = new int[source.length][];
        for (int i = 0; i < source.length; i++) {
            copy[i] = source[i].clone();
        }
        return copy;
    }
}