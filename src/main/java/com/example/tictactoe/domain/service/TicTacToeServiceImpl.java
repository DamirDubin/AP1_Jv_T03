package com.example.tictactoe.domain.service;

import com.example.tictactoe.datasource.repository.GameRepository;
import com.example.tictactoe.domain.model.CurrentGame;
import com.example.tictactoe.domain.model.GameField;
import org.springframework.stereotype.Service;
import java.util.Random;
import java.util.UUID;

@Service  // Spring аннотация для сервисного слоя
public class TicTacToeServiceImpl implements TicTacToeService {

    private final GameRepository gameRepository;
    private final MinimaxAlgorithm minimaxAlgorithm;
    private final Random random = new Random();

    // Конструктор с внедрением зависимостей
    public TicTacToeServiceImpl(GameRepository gameRepository, MinimaxAlgorithm minimaxAlgorithm) {
        this.gameRepository = gameRepository;
        this.minimaxAlgorithm = minimaxAlgorithm;
    }

    @Override
    public int[] getNextMove(UUID gameId) {
        CurrentGame game = gameRepository.findById(gameId);
        if (game == null) {
            throw new IllegalArgumentException("Game not found: " + gameId);
        }

        GameField field = game.getGameField();
        int[][] board = field.getField();

        // Используем алгоритм минимакс только для расчета
        return minimaxAlgorithm.findBestMove(board, 2);
    }

    @Override
    public CurrentGame makeComputerMove(UUID gameId) {
        CurrentGame game = gameRepository.findById(gameId);
        if (game == null) {
            throw new IllegalArgumentException("Game not found: " + gameId);
        }

        // Вычисляем лучший ход
        int[] bestMove = getNextMove(gameId);

        // Делаем ход компьютера
        return makeMove(gameId, bestMove[0], bestMove[1], 2);
    }


    @Override
    public boolean validateField(UUID gameId, int[][] newField) {
        CurrentGame game = gameRepository.findById(gameId);
        if (game == null) return false;

        int[][] currentField = game.getGameField().getField();

        // Проверяем размеры поля
        if (newField.length != 3 || newField[0].length != 3) {
            return false;
        }

        // Подсчитываем изменения и проверяем их корректность
        int changes = 0;
        int currentPlayerMoves = 0;
        int newPlayerMoves = 0;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                int current = currentField[i][j];
                int newVal = newField[i][j];

                // Проверяем допустимые значения
                if (newVal != 0 && newVal != 1 && newVal != 2) {
                    return false;
                }

                // Если есть различие
                if (current != newVal) {
                    changes++;

                    // Проверяем корректность изменения
                    if (current != 0) {
                        // Нельзя менять уже занятую клетку
                        return false;
                    }
                    if (newVal == 0) {
                        // Нельзя удалять ход
                        return false;
                    }
                }

                // Подсчитываем ходы для проверки очередности
                if (current == 1 || current == 2) currentPlayerMoves++;
                if (newVal == 1 || newVal == 2) newPlayerMoves++;
            }
        }

        if (changes > 0) {
            // Новое поле должно содержать на один ход больше
            if (newPlayerMoves != currentPlayerMoves + 1) {
                return false;
            }

            // Должно быть ровно одно изменение
            if (changes != 1) {
                return false;
            }

            // Проверяем правильную очередность ходов
            int nextPlayer = (currentPlayerMoves % 2 == 0) ? 1 : 2;

            // Находим, какой символ был добавлен
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (currentField[i][j] == 0 && newField[i][j] != 0) {
                        if (newField[i][j] != nextPlayer) {
                            return false;
                        }
                    }
                }
            }
        } else {
            // Если изменений нет, поле должно быть идентичным
            if (newPlayerMoves != currentPlayerMoves) {
                return false;
            }
        }

        return true;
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
    public CurrentGame createNewGame() {
        return createNewGame(false); // по умолчанию компьютер не начинает
    }

    @Override
    public CurrentGame createNewGame(boolean computerStarts) {
        // Всегда создаем поле 3x3
        CurrentGame newGame = new CurrentGame(3);

        if (computerStarts) {
            newGame.setCurrentPlayer(2);
        }

        gameRepository.save(newGame);

        if (computerStarts) {
            // Компьютер делает первый ход (играет за O - 2)
            makeFirstComputerMove(newGame);
        }

        return getGame(newGame.getId());
    }

    private void makeFirstComputerMove(CurrentGame game) {
        int x,y;

        if (random.nextDouble() < 0.5) {
            x = 1;
            y = 1;
        } else {
            x = random.nextInt(3);
            y = random.nextInt(3);
        }
        makeMove(game.getId(), x, y, 2);
    }
    @Override
    public CurrentGame makeMove(UUID gameId, int x, int y, int player) {
        CurrentGame game = gameRepository.findById(gameId);
        if (game == null) {
            throw new IllegalArgumentException("Game not found: " + gameId);
        }

        if (game.getCurrentPlayer() != player) {
            throw new IllegalArgumentException(
                    "Not your turn! Current player: " + game.getCurrentPlayer() +
                            ", but you tried to move as: " + player
            );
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

        // Меняем игрока после хода
        game.switchPlayer();

        // Сохраняем
        gameRepository.save(game);

        return game;
    }

    @Override
    public CurrentGame getGame(UUID gameId) {
        return gameRepository.findById(gameId);
    }
}