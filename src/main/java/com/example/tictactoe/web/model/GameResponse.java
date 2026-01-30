package com.example.tictactoe.web.model;

import java.util.UUID;

public class GameResponse {
    private UUID gameId;
    private int[][] field;
    private boolean gameOver;
    private int winner; // 0 - нет победителя/ничья, 1 - игрок, 2 - компьютер

    // Геттеры и сеттеры
    public UUID getGameId() { return gameId; }
    public void setGameId(UUID gameId) { this.gameId = gameId; }

    public int[][] getField() { return field; }
    public void setField(int[][] field) { this.field = field; }

    public boolean isGameOver() { return gameOver; }
    public void setGameOver(boolean gameOver) { this.gameOver = gameOver; }

    public int getWinner() { return winner; }
    public void setWinner(int winner) { this.winner = winner; }
}