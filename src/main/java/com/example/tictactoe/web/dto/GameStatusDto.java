package com.example.tictactoe.web.dto;

import java.util.UUID;

public class GameStatusDto {
    private UUID gameId;
    private boolean gameOver;
    private int[][] field;
    private int winner; // 0 - ничья, 1 - игрок, 2 - компьютер
    private String message;
    private String status;

    // Конструкторы
    public GameStatusDto() {}

    public GameStatusDto(UUID gameId, boolean gameOver, int[][] field,
                         int winner, String message, String status) {
        this.gameId = gameId;
        this.gameOver = gameOver;
        this.field = field;
        this.winner = winner;
        this.message = message;
        this.status = status;
    }

    // Геттеры и сеттеры
    public UUID getGameId() { return gameId; }
    public void setGameId(UUID gameId) { this.gameId = gameId; }

    public boolean isGameOver() { return gameOver; }
    public void setGameOver(boolean gameOver) { this.gameOver = gameOver; }

    public int[][] getField() { return field; }
    public void setField(int[][] field) { this.field = field; }

    public int getWinner() { return winner; }
    public void setWinner(int winner) { this.winner = winner; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}