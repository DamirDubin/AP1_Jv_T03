package com.example.tictactoe.web.controller;

import com.example.tictactoe.domain.model.CurrentGame;
import com.example.tictactoe.domain.service.TicTacToeService;
import com.example.tictactoe.web.mapper.GameWebMapper;
import com.example.tictactoe.web.dto.GameStatusDto;
import com.example.tictactoe.web.dto.NewGameDto;
import com.example.tictactoe.web.model.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

            NewGameDto response = gameService.createNewGameDto(computerStarts);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return createInternalErrorResponse(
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

            CurrentGame updatedGame = gameService.makeMove(gameId, request.getX(), request.getY(), request.getPlayer());
            CurrentGameModel response = gameWebMapper.toWebModel(updatedGame);
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return createBadRequestResponse(e.getMessage(), "/api/game/" + gameId + "/move");
        } catch (Exception e) {
            return createInternalErrorResponse(
                    "Ошибка при выполнении хода: " + e.getMessage(),
                    "/api/game/" + gameId + "/move"
            );
        }
    }

    // Ход компьютера
    @PostMapping("/{gameId}/computer")
    public ResponseEntity<?> computerMove(@PathVariable UUID gameId) {
        try {

            CurrentGame updatedGame = gameService.makeComputerMove(gameId);
            CurrentGameModel response = gameWebMapper.toWebModel(updatedGame);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return createBadRequestResponse(e.getMessage(), "/api/game/" + gameId + "/computer");
        } catch (Exception e) {
            return createInternalErrorResponse(
                    "Ошибка при ходе компьютера: " + e.getMessage(),
                    "/api/game/" + gameId + "/computer"
            );
        }
    }

    // Метод POST /game/{UUID текущей игры}
    // который отправляет текущую игру с обновленным игровым полем пользователем
    // и получает в ответ текущую игру с обновленным игровым полем компьютером
    @PostMapping("/{gameId}")
    public ResponseEntity<?> playerAndComputerMove(
            @PathVariable UUID gameId,
            @RequestBody GameFieldModel updatedFieldModel) {

        try {
            // Используем сервисный метод
            CurrentGame resultGame = gameService.processUpdatedField(gameId, updatedFieldModel.getField());

            // Возвращаем результат
            CurrentGameModel response = gameWebMapper.toWebModel(resultGame);
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return createBadRequestResponse(e.getMessage(), "/api/game/" + gameId);
        } catch (Exception e) {
            return createInternalErrorResponse(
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
                return createNotFoundResponse(gameId, "/api/game/" + gameId);
            }

            CurrentGameModel response = gameWebMapper.toWebModel(game);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return createInternalErrorResponse(
                    "Ошибка при получении игры: " + e.getMessage(),
                    "/api/game/" + gameId
            );
        }
    }

    // Проверка состояния игры (статус)
    @GetMapping("/{gameId}/status")
    public ResponseEntity<?> getGameStatus(@PathVariable UUID gameId) {
        try {
            // Используем метод, возвращающий DTO
            GameStatusDto response = gameService.getGameStatusDto(gameId);
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            // Игра не найдена
            return createNotFoundResponse(gameId, "/api/game/" + gameId + "/status");
        } catch (Exception e) {
            return createInternalErrorResponse(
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

    //Вспомогательные методы

    private ResponseEntity<ErrorResponse> createErrorResponse(
            HttpStatus status, String error, String message, String path) {
        ErrorResponse errorResponse = new ErrorResponse(status.value(), error, message, path);
        return ResponseEntity.status(status).body(errorResponse);
    }

    private ResponseEntity<ErrorResponse> createBadRequestResponse(String message, String path) {
        return createErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", message, path);
    }

    private ResponseEntity<ErrorResponse> createInternalErrorResponse(String message, String path) {
        return createErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", message, path);
    }

    private ResponseEntity<ErrorResponse> createNotFoundResponse(UUID gameId, String path) {
        return createErrorResponse(
                HttpStatus.NOT_FOUND,
                "Game Not Found",
                "Игра с ID " + gameId + " не найдена",
                path
        );
    }
}