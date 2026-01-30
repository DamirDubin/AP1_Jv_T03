package com.example.tictactoe.domain.model;

import java.util.UUID;

public class CurrentGame {
    private UUID id;
    private GameField gameField;
    private int currentPlayer; // 1 - игрок, 2 - компьютер

    public CurrentGame() {
        this.id = UUID.randomUUID();
        this.gameField = new GameField(3); // Стандартное поле 3x3
        this.currentPlayer = 1; // Начинает игрок
    }

    public CurrentGame(int size) {
        this.id = UUID.randomUUID();
        this.gameField = new GameField(size);
        this.currentPlayer = 1;
    }

    // Геттеры и сеттеры
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public GameField getGameField() { return gameField; }
    public void setGameField(GameField gameField) { this.gameField = gameField; }

    public int getCurrentPlayer() { return currentPlayer; }
    public void setCurrentPlayer(int currentPlayer) { this.currentPlayer = currentPlayer; }

    // Смена игрока
    public void switchPlayer() {
        currentPlayer = (currentPlayer == 1) ? 2 : 1;
    }
}
