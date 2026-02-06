package com.example.tictactoe.datasource.repository;

import com.example.tictactoe.domain.model.CurrentGame;
import java.util.UUID;

/**
 * Интерфейс репозитория для работы с играми
 */
public interface GameRepository {

    //Сохраняет текущую игру
    CurrentGame save(CurrentGame game);

    // Получает текущую игру по ID
    CurrentGame findById(UUID id);

//    //Проверяет существование игры по ID
    boolean existsById(UUID id);
//
//    //Удаляет игру по ID
    void deleteById(UUID id);
}