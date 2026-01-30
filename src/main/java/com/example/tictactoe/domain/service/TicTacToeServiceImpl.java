package com.example.tictactoe.domain.service;

import com.example.tictactoe.datasource.repository.GameRepository;
import com.example.tictactoe.domain.model.CurrentGame;
import com.example.tictactoe.domain.model.GameField;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service  // Spring аннотация для сервисного слоя
public class TicTacToeServiceImpl implements TicTacToeService {

    private final GameRepository gameRepository;
    private final MinimaxAlgorithm minimaxAlgorithm;

    // Конструктор с внедрением зависимостей
    public TicTacToeServiceImpl(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
        this.minimaxAlgorithm = new MinimaxAlgorithm();
    }

    @Override
    public int[][] getNextMove(UUID gameId) {
        CurrentGame game = gameRepository.findById(gameId);
        if (game == null) {
            throw new IllegalArgumentException("Game not found: " + gameId);
        }

        GameField field = game.getGameField();
        int[][] board = field.getField();

        // Используем алгоритм минимакс для нахождения лучшего хода
        int[] bestMove = minimaxAlgorithm.findBestMove(board, 2); // 2 - компьютер

        // Делаем ход
        board[bestMove[0]][bestMove[1]] = 2;
        field.setField(board);

        // Сохраняем обновленную игру
        gameRepository.save(game);

        return board;
    }

    @Override
    public boolean validateField(UUID gameId, int[][] newField) {
        CurrentGame game = gameRepository.findById(gameId);
        if (game == null) return false;

        int[][] currentField = game.getGameField().getField();

        // Проверяем что новое поле отличается только одним ходом
        int differences = 0;
        for (int i = 0; i < currentField.length; i++) {
            for (int j = 0; j < currentField[i].length; j++) {
                if (currentField[i][j] != newField[i][j]) {
                    differences++;
                    // Проверяем что изменение допустимо
                    if (currentField[i][j] != 0 || (newField[i][j] != 1 && newField[i][j] != 2)) {
                        return false;
                    }
                }
            }
        }

        return differences == 1; // Должно быть ровно одно изменение
    }

    @Override
    public boolean isGameOver(UUID gameId) {
        CurrentGame game = gameRepository.findById(gameId);
        if (game == null) return true;

        GameField field = game.getGameField();
        int[][] board = field.getField();

        // Проверка на победу игрока (1)
        if (field.checkWin(1)) return true;

        // Проверка на победу компьютера (2)
        if (field.checkWin(2)) return true;

        // Проверка на ничью
        return field.isDraw();
    }

    @Override
    public CurrentGame createNewGame(int size) {
        CurrentGame newGame = new CurrentGame(size);
        gameRepository.save(newGame);
        return newGame;
    }

    @Override
    public CurrentGame makeMove(UUID gameId, int x, int y, int player) {
        CurrentGame game = gameRepository.findById(gameId);
        if (game == null) {
            throw new IllegalArgumentException("Game not found: " + gameId);
        }

        GameField field = game.getGameField();
        int[][] board = field.getField();

        // Проверка что клетка свободна
        if (board[x][y] != 0) {
            throw new IllegalArgumentException("Cell is already occupied");
        }

        // Делаем ход
        board[x][y] = player;
        field.setField(board);

        // Сохраняем
        gameRepository.save(game);

        return game;
    }

    @Override
    public CurrentGame getGame(UUID gameId) {
        return gameRepository.findById(gameId);
    }
}