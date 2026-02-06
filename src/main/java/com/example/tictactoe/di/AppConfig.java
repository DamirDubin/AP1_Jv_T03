package com.example.tictactoe.di;

import com.example.tictactoe.datasource.mapper.GameMapper;
import com.example.tictactoe.datasource.repository.GameRepository;
import com.example.tictactoe.datasource.repository.GameRepositoryImpl;
import com.example.tictactoe.domain.service.MinimaxAlgorithm;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public GameMapper gameMapper() {
        return new GameMapper();
    }

    @Bean
    public GameRepository gameRepository(GameMapper gameMapper) {
        return new GameRepositoryImpl(gameMapper); // Передаем GameMapper
    }

    @Bean
    public MinimaxAlgorithm minimaxAlgorithm() {
        return new MinimaxAlgorithm();
    }

}