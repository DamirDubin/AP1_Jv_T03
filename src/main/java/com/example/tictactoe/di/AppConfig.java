package com.example.tictactoe.di;

import com.example.tictactoe.datasource.repository.GameRepository;
import com.example.tictactoe.domain.service.TicTacToeService;
import com.example.tictactoe.domain.service.TicTacToeServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public GameRepository gameRepository() {
        return new GameRepository();
    }
}