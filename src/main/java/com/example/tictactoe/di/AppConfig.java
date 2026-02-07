package com.example.tictactoe.di;

import com.example.tictactoe.datasource.mapper.GameMapper;
import com.example.tictactoe.datasource.repository.GameRepository;
import com.example.tictactoe.datasource.repository.GameRepositoryImpl;
import com.example.tictactoe.domain.service.MinimaxAlgorithm;
import com.example.tictactoe.domain.service.TicTacToeService;
import com.example.tictactoe.domain.service.TicTacToeServiceImpl;
import com.example.tictactoe.web.mapper.GameWebMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Конфигурация зависимостей для Spring приложения
 */
@Configuration
public class AppConfig {

    // 1. Создаем бин GameMapper
    @Bean
    public GameMapper gameMapper() {
        return new GameMapper();
    }

    // 2. Создаем бин GameRepository с зависимостью от GameMapper
    @Bean
    public GameRepository gameRepository(GameMapper gameMapper) {
        return new GameRepositoryImpl(gameMapper);
    }

    // 3. Создаем бин MinimaxAlgorithm (domain слой, без Spring аннотаций)
    @Bean
    public MinimaxAlgorithm minimaxAlgorithm() {
        return new MinimaxAlgorithm();
    }

    // 4. Создаем бин TicTacToeService с зависимостями
    @Bean
    public TicTacToeService ticTacToeService(
            GameRepository gameRepository,
            MinimaxAlgorithm minimaxAlgorithm) {
        return new TicTacToeServiceImpl(gameRepository, minimaxAlgorithm);
    }

    @Bean
    public GameWebMapper gameWebMapper() {
        return new GameWebMapper();
    }
}