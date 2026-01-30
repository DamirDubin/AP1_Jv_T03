package com.example.tictactoe.domain.model;

public class GameField {
    private int[][] field;
    private int size;

    public GameField(int size) {
        this.size = size;
        this.field = new int[size][size];
    }

    public int[][] getField() {
        return field;
    }

    public void setField(int[][] field) {
        this.field = field;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    // Проверка на победу
    public boolean checkWin(int player) {
        // Проверка строк
        for (int i = 0; i < size; i++) {
            boolean win = true;
            for (int j = 0; j < size; j++) {
                if (field[i][j] != player) {
                    win = false;
                    break;
                }
            }
            if (win) return true;
        }

        // Проверка столбцов
        for (int j = 0; j < size; j++) {
            boolean win = true;
            for (int i = 0; i < size; i++) {
                if (field[i][j] != player) {
                    win = false;
                    break;
                }
            }
            if (win) return true;
        }

        // Проверка диагоналей
        boolean winDiagonal1 = true;
        boolean winDiagonal2 = true;
        for (int i = 0; i < size; i++) {
            if (field[i][i] != player) winDiagonal1 = false;
            if (field[i][size - 1 - i] != player) winDiagonal2 = false;
        }

        return winDiagonal1 || winDiagonal2;
    }

    // Проверка на ничью
    public boolean isDraw() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (field[i][j] == 0) return false;
            }
        }
        return true;
    }
}
