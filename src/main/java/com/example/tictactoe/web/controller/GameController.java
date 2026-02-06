// GameController.java (объединенная версия)
package com.example.tictactoe.web.controller;

import com.example.tictactoe.domain.model.CurrentGame;
import com.example.tictactoe.domain.service.TicTacToeService;
import com.example.tictactoe.web.mapper.GameWebMapper;
import com.example.tictactoe.web.model.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

@RestController
@RequestMapping("/api/game")
@CrossOrigin(origins = "*")
public class GameController {

    private final TicTacToeService gameService;
    private final GameWebMapper gameWebMapper;
    private final Random random = new Random();

    public GameController(TicTacToeService gameService, GameWebMapper gameWebMapper)
    {
        this.gameService = gameService;
        this.gameWebMapper = gameWebMapper;
    }

    // Создание новой игры
    @PostMapping("/new")
    public ResponseEntity<?> createNewGame(@RequestBody(required = false) GameRequest request) {
        try {
            boolean computerStarts;
            if (request != null && request.getComputerStarts() != null) {
                computerStarts = request.getComputerStarts();
            } else {
                computerStarts = random.nextBoolean(); // 50% вероятность
            }

            CurrentGame game = gameService.createNewGame(computerStarts);

            // Используем маппер
            CurrentGameModel response = gameWebMapper.toWebModel(game);

            // Добавляем computerStarted через расширенный объект
            Map<String, Object> extendedResponse = new HashMap<>();
            extendedResponse.put("gameId", response.getGameId());
            extendedResponse.put("gameField", response.getGameField());
            extendedResponse.put("currentPlayer", response.getCurrentPlayer());
            extendedResponse.put("status", response.getStatus());
            extendedResponse.put("computerStarted", computerStarts);

            return ResponseEntity.ok(extendedResponse);

        } catch (Exception e) {
            return createErrorResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Internal Server Error",
                    "Ошибка при создании игры: " + e.getMessage(),
                    "/api/game/new"
            );
        }
    }

    // Ход игрока
    @PostMapping("/{gameId}/move")
    public ResponseEntity<?> playerMove(
            @PathVariable UUID gameId,
            @RequestBody PlayerMoveRequest request) {

        try {
            CurrentGame game = gameService.getGame(gameId);
            if (game == null) {
                return createErrorResponse(
                        HttpStatus.NOT_FOUND,
                        "Game Not Found",
                        "Игра с ID " + gameId + " не найдена",
                        "/api/game/" + gameId + "/move"
                );
            }

            // Проверяем, что ход делает игрок 1
            if (game.getCurrentPlayer() != 1) {
                return createErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        "Not Your Turn",
                        "Сейчас ходит компьютер",
                        "/api/game/" + gameId + "/move"
                );
            }

            CurrentGame updatedGame = gameService.makeMove(gameId, request.getX(), request.getY(), request.getPlayer());
            CurrentGameModel response = gameWebMapper.toWebModel(updatedGame);
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return createErrorResponse(
                    HttpStatus.BAD_REQUEST,
                    "Bad Request",
                    e.getMessage(),
                    "/api/game/" + gameId + "/move"
            );
        } catch (Exception e) {
            return createErrorResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Internal Server Error",
                    "Ошибка при выполнении хода: " + e.getMessage(),
                    "/api/game/" + gameId + "/move"
            );
        }
    }

    // Ход компьютера
    @PostMapping("/{gameId}/computer")
    public ResponseEntity<?> computerMove(@PathVariable UUID gameId) {
        try {
            CurrentGame game = gameService.getGame(gameId);
            if (game == null) {
                return createErrorResponse(
                        HttpStatus.NOT_FOUND,
                        "Game Not Found",
                        "Игра с ID " + gameId + " не найдена",
                        "/api/game/" + gameId + "/computer"
                );
            }

            // Проверяем, что ход делает компьютер (игрок 2)
            if (game.getCurrentPlayer() != 2) {
                return createErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        "Not Computer's Turn",
                        "Сейчас ходит игрок",
                        "/api/game/" + gameId + "/computer"
                );
            }

            CurrentGame updatedGame = gameService.makeComputerMove(gameId);
            CurrentGameModel response = gameWebMapper.toWebModel(updatedGame);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return createErrorResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Internal Server Error",
                    "Ошибка при ходе компьютера: " + e.getMessage(),
                    "/api/game/" + gameId + "/computer"
            );
        }
    }

    @PostMapping("/{gameId}")
    public ResponseEntity<?> playerAndComputerMove(
            @PathVariable UUID gameId,
            @RequestBody PlayerMoveRequest request) {

        try {
            // 1. Сначала выполняем ход игрока
            CurrentGame afterPlayerMove = gameService.makeMove(gameId, request.getX(), request.getY(), request.getPlayer());

            // 2. Проверяем, не окончена ли игра
            if (afterPlayerMove.getGameField().checkWin(1) ||
                    afterPlayerMove.getGameField().checkWin(2) ||
                    afterPlayerMove.getGameField().isDraw()) {
                CurrentGameModel response = gameWebMapper.toWebModel(afterPlayerMove);
                return ResponseEntity.ok(response);
            }

            // 3. Выполняем ход компьютера
            try {
                CurrentGame afterComputerMove = gameService.makeComputerMove(gameId);
                CurrentGameModel response = gameWebMapper.toWebModel(afterComputerMove);
                return ResponseEntity.ok(response);
            } catch (IllegalArgumentException e) {
                // Если компьютер не может сделать ход, возвращаем состояние после хода игрока
                CurrentGameModel response = gameWebMapper.toWebModel(afterPlayerMove);
                return ResponseEntity.ok(response);
            }

        } catch (IllegalArgumentException e) {
            return createErrorResponse(
                    HttpStatus.BAD_REQUEST,
                    "Bad Request",
                    e.getMessage(),
                    "/api/game/" + gameId
            );
        } catch (Exception e) {
            return createErrorResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Internal Server Error",
                    "Ошибка при выполнении ходов: " + e.getMessage(),
                    "/api/game/" + gameId
            );
        }
    }

    // Получение состояния игры
    @GetMapping("/{gameId}")
    public ResponseEntity<?> getGameState(@PathVariable UUID gameId) {
        try {
            CurrentGame game = gameService.getGame(gameId);
            if (game == null) {
                return createErrorResponse(
                        HttpStatus.NOT_FOUND,
                        "Game Not Found",
                        "Игра с ID " + gameId + " не найдена",
                        "/api/game/" + gameId
                );
            }

            CurrentGameModel response = gameWebMapper.toWebModel(game);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return createErrorResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Internal Server Error",
                    "Ошибка при получении игры: " + e.getMessage(),
                    "/api/game/" + gameId
            );
        }
    }

    // Проверка состояния игры (статус)
    @GetMapping("/{gameId}/status")
    public ResponseEntity<?> getGameStatus(@PathVariable UUID gameId) {
        try {
            CurrentGame game = gameService.getGame(gameId);
            if (game == null) {
                return createErrorResponse(
                        HttpStatus.NOT_FOUND,
                        "Game Not Found",
                        "Игра с ID " + gameId + " не найдена",
                        "/api/game/" + gameId + "/status"
                );
            }

            boolean gameOver = gameService.isGameOver(gameId);
            int[][] field = game.getGameField().getField();

            Map<String, Object> response = new HashMap<>();
            response.put("gameId", gameId);
            response.put("gameOver", gameOver);
            response.put("field", field);

            // Определяем победителя если игра окончена
            if (gameOver) {
                if (game.getGameField().checkWin(1)) {
                    response.put("winner", 1);
                    response.put("message", "Player X wins!");
                } else if (game.getGameField().checkWin(2)) {
                    response.put("winner", 2);
                    response.put("message", "Player O wins!");
                } else {
                    response.put("winner", 0);
                    response.put("message", "It's a draw!");
                }
            } else {
                response.put("winner", 0);
                response.put("message", "Game in progress");
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return createErrorResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Internal Server Error",
                    "Ошибка при получении статуса: " + e.getMessage(),
                    "/api/game/" + gameId + "/status"
            );
        }
    }

    // Валидация игрового поля
    @PostMapping("/{gameId}/validate")
    public ResponseEntity<?> validateField(
            @PathVariable UUID gameId,
            @RequestBody GameFieldModel request) {

        try {
            boolean isValid = gameService.validateField(gameId, request.getField());

            if (isValid) {
                return ResponseEntity.ok().build();
            } else {
                return createErrorResponse(
                        HttpStatus.BAD_REQUEST,
                        "Invalid Game Field",
                        "Некорректное игровое поле",
                        "/api/game/" + gameId + "/validate"
                );
            }

        } catch (Exception e) {
            return createErrorResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Internal Server Error",
                    "Ошибка при валидации: " + e.getMessage(),
                    "/api/game/" + gameId + "/validate"
            );
        }
    }

    //Вспомогательный метод
    private ResponseEntity<ErrorResponse> createErrorResponse(
            HttpStatus status, String error, String message, String path) {
        ErrorResponse errorResponse = new ErrorResponse(status.value(), error, message, path);
        return ResponseEntity.status(status).body(errorResponse);
    }
}