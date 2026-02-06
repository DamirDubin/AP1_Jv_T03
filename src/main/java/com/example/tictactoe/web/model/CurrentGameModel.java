// [file name]: CurrentGameModel.java
package com.example.tictactoe.web.model;

import java.util.UUID;

public class CurrentGameModel {
    private UUID gameId;
    private GameFieldModel gameField;
    private int currentPlayer; // 1 - игрок (X), 2 - компьютер (O)
    private String status;

    public CurrentGameModel() {}

    // Геттеры и сеттеры
    public UUID getGameId() { return gameId; }
    public void setGameId(UUID gameId) { this.gameId = gameId; }

    public GameFieldModel getGameField() { return gameField; }
    public void setGameField(GameFieldModel gameField) { this.gameField = gameField; }

    public int getCurrentPlayer() { return currentPlayer; }
    public void setCurrentPlayer(int currentPlayer) { this.currentPlayer = currentPlayer; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // Вспомогательный метод
    public boolean isGameOver() {
        return "PLAYER_WIN".equals(status) ||
                "COMPUTER_WIN".equals(status) ||
                "DRAW".equals(status);
    }
}