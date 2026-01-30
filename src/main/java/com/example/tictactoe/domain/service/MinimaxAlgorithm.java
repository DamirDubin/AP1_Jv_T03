package com.example.tictactoe.domain.service;

import org.springframework.stereotype.Component;

@Component  // Spring будет управлять этим компонентом
public class MinimaxAlgorithm {

    public int[] findBestMove(int[][] board, int player) {
        int bestScore = Integer.MIN_VALUE;
        int[] bestMove = new int[]{-1, -1};

        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                if (board[i][j] == 0) { // Пустая клетка
                    board[i][j] = player;
                    int score = minimax(board, 0, false, player);
                    board[i][j] = 0; // Отмена хода

                    if (score > bestScore) {
                        bestScore = score;
                        bestMove[0] = i;
                        bestMove[1] = j;
                    }
                }
            }
        }

        return bestMove;
    }

    private int minimax(int[][] board, int depth, boolean isMaximizing, int player) {
        int opponent = (player == 1) ? 2 : 1;

        // Оценка состояния
        int score = evaluate(board, player, opponent);

        // Если игра окончена
        if (score == 10) return score - depth;
        if (score == -10) return score + depth;
        if (!hasEmptyCells(board)) return 0;

        if (isMaximizing) {
            int best = Integer.MIN_VALUE;
            for (int i = 0; i < board.length; i++) {
                for (int j = 0; j < board[i].length; j++) {
                    if (board[i][j] == 0) {
                        board[i][j] = player;
                        best = Math.max(best, minimax(board, depth + 1, false, player));
                        board[i][j] = 0;
                    }
                }
            }
            return best;
        } else {
            int best = Integer.MAX_VALUE;
            for (int i = 0; i < board.length; i++) {
                for (int j = 0; j < board[i].length; j++) {
                    if (board[i][j] == 0) {
                        board[i][j] = opponent;
                        best = Math.min(best, minimax(board, depth + 1, true, player));
                        board[i][j] = 0;
                    }
                }
            }
            return best;
        }
    }

    private int evaluate(int[][] board, int player, int opponent) {
        // Проверка на победу для игрока
        if (checkWin(board, player)) return 10;
        // Проверка на победу для оппонента
        if (checkWin(board, opponent)) return -10;
        return 0; // Ничья или игра продолжается
    }

    private boolean checkWin(int[][] board, int player) {
        int size = board.length;

        // Проверка строк
        for (int i = 0; i < size; i++) {
            boolean win = true;
            for (int j = 0; j < size; j++) {
                if (board[i][j] != player) {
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
                if (board[i][j] != player) {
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
            if (board[i][i] != player) winDiagonal1 = false;
            if (board[i][size - 1 - i] != player) winDiagonal2 = false;
        }

        return winDiagonal1 || winDiagonal2;
    }

    private boolean hasEmptyCells(int[][] board) {
        for (int[] row : board) {
            for (int cell : row) {
                if (cell == 0) return true;
            }
        }
        return false;
    }
}