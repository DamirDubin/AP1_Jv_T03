package com.example.tictactoe.web.controller;

import com.example.tictactoe.domain.model.CurrentGame;
import com.example.tictactoe.domain.service.TicTacToeService;
import com.example.tictactoe.web.model.GameRequest;
import com.example.tictactoe.web.model.GameResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/game")
public class GameController {

    private final TicTacToeService gameService;

    public GameController(TicTacToeService gameService) {
        this.gameService = gameService;
    }

    // Создание новой игры
    @PostMapping("/new")
    public ResponseEntity<GameResponse> createNewGame() {
        CurrentGame game = gameService.createNewGame(3);

        GameResponse response = new GameResponse();
        response.setGameId(game.getId());
        response.setField(game.getGameField().getField());
        response.setGameOver(false);
        response.setWinner(0);

        return ResponseEntity.ok(response);
    }

    // Ход игрока
    @PostMapping("/{gameId}/move")
    public ResponseEntity<GameResponse> playerMove(
            @PathVariable UUID gameId,
            @RequestBody GameRequest request) {

        CurrentGame game = gameService.makeMove(gameId, request.getX(), request.getY(), 1);

        GameResponse response = createGameResponse(game);
        return ResponseEntity.ok(response);
    }

    // Ход компьютера
    @PostMapping("/{gameId}/computer")
    public ResponseEntity<GameResponse> computerMove(@PathVariable UUID gameId) {
        // Получаем следующий ход компьютера
        int[][] computerMove = gameService.getNextMove(gameId);

        // Получаем обновленную игру
        CurrentGame game = gameService.getGame(gameId);

        GameResponse response = createGameResponse(game);
        return ResponseEntity.ok(response);
    }

    // Получить состояние игры
    @GetMapping("/{gameId}")
    public ResponseEntity<GameResponse> getGameState(@PathVariable UUID gameId) {
        CurrentGame game = gameService.getGame(gameId);
        if (game == null) {
            return ResponseEntity.notFound().build();
        }

        GameResponse response = createGameResponse(game);
        return ResponseEntity.ok(response);
    }

    // Вспомогательный метод для создания ответа
    private GameResponse createGameResponse(CurrentGame game) {
        GameResponse response = new GameResponse();
        response.setGameId(game.getId());
        response.setField(game.getGameField().getField());

        // Проверяем состояние игры
        boolean gameOver = gameService.isGameOver(game.getId());
        response.setGameOver(gameOver);

        if (gameOver) {
            // Определяем победителя
            if (game.getGameField().checkWin(1)) {
                response.setWinner(1);
            } else if (game.getGameField().checkWin(2)) {
                response.setWinner(2);
            } else {
                response.setWinner(0); // Ничья
            }
        } else {
            response.setWinner(0);
        }

        return response;
    }
}