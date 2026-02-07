package com.example.tictactoe.web.dto;

import java.util.UUID;

public class NewGameDto {
    private UUID gameId;
    private int[][] field;
    private int currentPlayer;
    private String status;
    private boolean computerStarted;

    // Конструкторы
    public NewGameDto() {}

    public NewGameDto(UUID gameId, int[][] field, int currentPlayer,
                      String status, boolean computerStarted) {
        this.gameId = gameId;
        this.field = field;
        this.currentPlayer = currentPlayer;
        this.status = status;
        this.computerStarted = computerStarted;
    }

    // Геттеры и сеттеры
    public UUID getGameId() { return gameId; }
    public void setGameId(UUID gameId) { this.gameId = gameId; }

    public int[][] getField() { return field; }
    public void setField(int[][] gameField) { this.field = gameField; }

    public int getCurrentPlayer() { return currentPlayer; }
    public void setCurrentPlayer(int currentPlayer) { this.currentPlayer = currentPlayer; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isComputerStarted() { return computerStarted; }
    public void setComputerStarted(boolean computerStarted) { this.computerStarted = computerStarted; }
}