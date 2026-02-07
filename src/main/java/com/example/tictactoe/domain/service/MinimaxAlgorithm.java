package com.example.tictactoe.domain.service;

import com.example.tictactoe.domain.model.GameField;

public class MinimaxAlgorithm {

    public int[] findBestMove(int[][] board, int player) {
        int bestScore = Integer.MIN_VALUE;
        int[] bestMove = new int[]{-1, -1};

        // Создаем временный GameField для проверки выигрышных комбинаций
        GameField tempField = new GameField(board.length);

        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                if (board[i][j] == 0) { // Пустая клетка

                    // Создаем копию доски
                    int[][] boardCopy = deepCopy(board);
                    boardCopy[i][j] = player;

                    // Обновляем временное поле
                    tempField.setField(boardCopy);

                    // Оцениваем ход
                    int score = minimax(tempField, 0, false, player);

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

    private int minimax(GameField field, int depth, boolean isMaximizing, int player) {
        int opponent = (player == 1) ? 2 : 1;
        int[][] board = field.getField();

        // Оценка состояния с использованием GameField
        int score = evaluate(field, player, opponent);

        // Если игра окончена
        if (score == 10) return score - depth;
        if (score == -10) return score + depth;
        if (!hasEmptyCells(board)) return 0;

        // Инициализируем best в зависимости от того, максимизируем мы или минимизируем
        int best = isMaximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        // Определяем, за кого делаем ход в этой итерации
        int currentPlayer = isMaximizing ? player : opponent;

        // Определяем, какой будет следующий флаг isMaximizing
        boolean nextIsMaximizing = !isMaximizing;

        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                if (board[i][j] == 0) {
                    // ВЫНЕСЕННЫЙ ОБЩИЙ КОД
                    int[][] newBoard = deepCopy(board);
                    newBoard[i][j] = currentPlayer;

                    GameField newField = new GameField(board.length);
                    newField.setField(newBoard);

                    // Рекурсивный вызов
                    int currentScore = minimax(newField, depth + 1, nextIsMaximizing, player);

                    // Выбираем лучший результат в зависимости от режима
                    if (isMaximizing) {
                        best = Math.max(best, currentScore);
                    } else {
                        best = Math.min(best, currentScore);
                    }
                }
            }
        }

        return best;
    }

    private int evaluate(GameField field, int player, int opponent) {
        // Проверка на победу для игрока
        if (field.checkWin(player)) return 10;
        // Проверка на победу для оппонента
        if (field.checkWin(opponent)) return -10;
        return 0; // Ничья или игра продолжается
    }

    private boolean hasEmptyCells(int[][] board) {
        for (int[] row : board) {
            for (int cell : row) {
                if (cell == 0) return true;
            }
        }
        return false;
    }

    // Вспомогательный метод для глубокого копирования массива
    private int[][] deepCopy(int[][] original) {
        if (original == null) return null;

        int[][] copy = new int[original.length][];
        for (int i = 0; i < original.length; i++) {
            copy[i] = original[i].clone();
        }
        return copy;
    }
}