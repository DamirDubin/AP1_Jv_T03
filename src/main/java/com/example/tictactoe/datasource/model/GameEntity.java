package com.example.tictactoe.datasource.model;

import java.util.UUID;

/**
 * Модель игры для хранения в datasource слое
 */
public class GameEntity {
    private UUID id;
    private int size;
    private int[][] field;
    private int currentPlayer; // 1 - игрок, 2 - компьютер

    // Конструкторы
    public GameEntity() {}

//    public GameEntity(UUID id, int size, int[][] field, int currentPlayer) {
//        this.id = id;
//        this.size = size;
//        this.field = field;
//        this.currentPlayer = currentPlayer;
//    }

    // Геттеры и сеттеры
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }

    public int[][] getField() {
        return field;
    }

    public void setField(int[][] field) {
        this.field = field;
    }

    public int getCurrentPlayer() {
        return currentPlayer;
    }

    public void setCurrentPlayer(int currentPlayer) {
        this.currentPlayer = currentPlayer;
    }
}