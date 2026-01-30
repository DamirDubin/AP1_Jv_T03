package com.example.tictactoe.domain.service;

import com.example.tictactoe.domain.model.CurrentGame;
import java.util.UUID;

public interface TicTacToeService {
    // Метод получения следующего хода алгоритмом "Минимакс"
    int[][] getNextMove(UUID gameId);

    // Метод валидации игрового поля
    boolean validateField(UUID gameId, int[][] field);

    // Метод проверки окончания игры
    boolean isGameOver(UUID gameId);

    // Дополнительные методы
    CurrentGame createNewGame(int size);
    CurrentGame makeMove(UUID gameId, int x, int y, int player);
    CurrentGame getGame(UUID gameId);
}
