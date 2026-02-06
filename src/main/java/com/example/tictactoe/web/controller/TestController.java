package com.example.tictactoe.web.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TestController {

    @GetMapping("/test")
    public String test() {
        return "API работает! Время: " + System.currentTimeMillis();
    }

    @GetMapping("/health")
    public String health() {
        return "{\"status\": \"OK\", \"service\": \"Tic-Tac-Toe\"}";
    }

}