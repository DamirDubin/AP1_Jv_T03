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

    public GameEntity(UUID id, int size, int[][] field, int currentPlayer) {
        this.id = id;
        this.size = size;
        this.field = field;
        this.currentPlayer = currentPlayer;
    }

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
        return deepCopyField(field);
    }

    public void setField(int[][] field) {
        if (field == null) {
            throw new IllegalArgumentException("Field cannot be null");
        }
        this.field = deepCopyField(field);
    }

    public int getCurrentPlayer() {
        return currentPlayer;
    }

    public void setCurrentPlayer(int currentPlayer) {
        this.currentPlayer = currentPlayer;
    }

    // Вспомогательный метод для глубокого копирования поля
    private int[][] deepCopyField(int[][] source) {
        if (source == null) {
            return null;
        }

        int[][] copy = new int[source.length][];
        for (int i = 0; i < source.length; i++) {
            if (source[i] != null) {
                copy[i] = source[i].clone();
            }
        }
        return copy;
    }
}