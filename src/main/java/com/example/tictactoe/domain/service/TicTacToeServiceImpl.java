package com.example.tictactoe.domain.service;

import com.example.tictactoe.datasource.repository.GameRepository;
import com.example.tictactoe.domain.model.CurrentGame;
import com.example.tictactoe.domain.model.GameField;
import com.example.tictactoe.web.dto.GameStatusDto;
import com.example.tictactoe.web.dto.NewGameDto;
import java.util.Random;
import java.util.UUID;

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

        // Проверка на ход компьютера
        if (game.getCurrentPlayer() != 2) {
            throw new IllegalArgumentException("It's not computer's turn. Current player: " + game.getCurrentPlayer());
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
        int currentPlayer = game.getCurrentPlayer();

        // Проверяем размеры поля
        if (newField.length != 3 || newField[0].length != 3) {
            return false;
        }

        // Подсчитываем изменения
        int changes = 0;
        int newMoveX = -1, newMoveY = -1;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                int current = currentField[i][j];
                int newVal = newField[i][j];

                // Проверяем допустимые значения
                if (newVal < 0 || newVal > 2) {
                    return false;
                }

                // Если есть различие
                if (current != newVal) {
                    changes++;
                    newMoveX = i;
                    newMoveY = j;

                    // Проверяем корректность изменения
                    if (current != 0) {
                        // Нельзя менять уже занятую клетку
                        return false;
                    }

                    // Проверяем, что новое значение соответствует текущему игроку
                    if (newVal != currentPlayer) {
                        return false;
                    }
                }
            }
        }

        // В начале игры поле может быть пустым - это валидно
        if (changes == 0) {
            // Проверяем, не пытается ли игрок сделать ход в уже занятую клетку
            // или отправить такое же поле (что тоже допустимо)
            return true;
        }

        // Должно быть ровно одно изменение для корректного хода
        if (changes != 1) {
            return false;
        }

        // Дополнительная проверка: новый ход должен быть в пустую клетку
        if (newMoveX != -1 && newMoveY != -1) {
            return currentField[newMoveX][newMoveY] == 0;
        }

        return true;
    }

    @Override
    public boolean isGameOver(UUID gameId) {
        CurrentGame game = gameRepository.findById(gameId);
        if (game == null) return true;

        GameField field = game.getGameField();

        // Проверка на победу игрока (1) или компьютера (2) или ничью
        return field.checkWin(1) || field.checkWin(2) || field.isDraw();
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
        int x = random.nextInt(3);
        int y = random.nextInt(3);

        if (random.nextDouble() < 0.5) {
            x = 1;
            y = 1;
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

        // Проверка, что клетка свободна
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

    @Override
    public CurrentGame processUpdatedField(UUID gameId, int[][] newField) {
        // 1. Получаем текущую игру
        CurrentGame currentGame = getGame(gameId);
        if (currentGame == null) {
            throw new IllegalArgumentException("Game not found: " + gameId);
        }

        // 2. Валидируем отправленное поле
        if (!validateField(gameId, newField)) {
            throw new IllegalArgumentException(
                    "Некорректное игровое поле: изменены предыдущие ходы или нарушена очередность"
            );
        }

        // 3. Находим разницу между текущим полем и отправленным
        int[][] currentField = currentGame.getGameField().getField();

        // Находим координаты хода пользователя
        int playerX = -1;
        int playerY = -1;
        int player = -1;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (currentField[i][j] != newField[i][j]) {
                    playerX = i;
                    playerY = j;
                    player = newField[i][j]; // Определяем, кто сделал ход
                    break;
                }
            }
            if (playerX != -1) break;
        }

        // 4. Проверяем, что нашли ход
        if (playerX == -1 || playerY == -1) {
            throw new IllegalArgumentException("Не обнаружено изменений в игровом поле");
        }

        // 5. Проверяем, что ход сделан текущим игроком
        if (player != currentGame.getCurrentPlayer()) {
            throw new IllegalArgumentException(
                    "Неправильная очередность ходов. Сейчас ходит игрок " + currentGame.getCurrentPlayer()
            );
        }

        // 6. Выполняем ход игрока и компьютера
        return makePlayerAndComputerMove(gameId, playerX, playerY, player);
    }

    @Override
    public CurrentGame makePlayerAndComputerMove(UUID gameId, int x, int y, int player) {
        // Выполняем ход игрока
        CurrentGame afterPlayerMove = makeMove(gameId, x, y, player);

        // Проверяем, окончена ли игра
        GameField field = afterPlayerMove.getGameField();

        // Проверяем, окончена ли игра
        if (field.isGameFinished()) {
            return afterPlayerMove;
        }

        try {
            // Если игра продолжается, выполняем ход компьютера
            return makeComputerMove(gameId);
        } catch (IllegalArgumentException e) {
            // Если компьютер не может сделать ход
            return afterPlayerMove;
        }
    }

    @Override
    public GameStatusDto getGameStatusDto(UUID gameId) {
        CurrentGame game = gameRepository.findById(gameId);
        if (game == null) {
            throw new IllegalArgumentException("Game not found: " + gameId);
        }

        GameField field = game.getGameField();
        boolean gameOver = isGameOver(gameId);

        // Определяем победителя и сообщение
        String status;
        int winner = 0;
        String message;

        if (gameOver) {
            if (field.checkWin(1)) {
                status = "PLAYER_WIN";
                winner = 1;
                message = "Player X wins!";
            } else if (field.checkWin(2)) {
                status = "COMPUTER_WIN";
                winner = 2;
                message = "Player O wins!";
            } else {
                status = "DRAW";
                message = "It's a draw!";
            }
        } else {
            status = "IN_PROGRESS";
            message = "Game in progress";
        }

        // Создаем копию поля для безопасности
        int[][] fieldCopy = copyField(field.getField());

        return new GameStatusDto(gameId, gameOver, fieldCopy, winner, message, status);
    }

    @Override
    public NewGameDto createNewGameDto(boolean computerStarts) {
        // Создаем игру
        CurrentGame newGame = new CurrentGame(3);

        if (computerStarts) {
            newGame.setCurrentPlayer(2);
        }

        gameRepository.save(newGame);

        if (computerStarts) {
            makeFirstComputerMove(newGame);
            // Обновляем игру после хода компьютера
            newGame = gameRepository.findById(newGame.getId());
        }

        // Определяем статус игры
        String status = "IN_PROGRESS";
        if (newGame.getGameField().checkWin(1)) {
            status = "PLAYER_WIN";
        } else if (newGame.getGameField().checkWin(2)) {
            status = "COMPUTER_WIN";
        } else if (newGame.getGameField().isDraw()) {
            status = "DRAW";
        }

        // Создаем копию поля для безопасности
        int[][] fieldCopy = copyField(newGame.getGameField().getField());

        return new NewGameDto(
                newGame.getId(),
                fieldCopy,
                newGame.getCurrentPlayer(),
                status,
                computerStarts
        );
    }

    // Вспомогательный метод для копирования поля
    private int[][] copyField(int[][] source) {
        if (source == null) return null;

        int[][] copy = new int[source.length][];
        for (int i = 0; i < source.length; i++) {
            copy[i] = source[i].clone();
        }
        return copy;
    }
}