package com.example.tictactoe.web.model;

public class GameFieldModel {
    private int[][] field;

    public GameFieldModel() {
        // Инициализация пустого поля 3x3
        this.field = new int[3][3];
    }

    public GameFieldModel(int[][] field) {
        this.field = field;
    }

    // Геттеры и сеттеры
    public int[][] getField() { return field; }
    public void setField(int[][] field) { this.field = field; }
}