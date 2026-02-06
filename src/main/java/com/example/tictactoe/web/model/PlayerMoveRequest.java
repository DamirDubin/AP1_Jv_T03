package com.example.tictactoe.web.model;

public class PlayerMoveRequest {
    private int x;       // Строка (0-2)
    private int y;       // Столбец (0-2)
    private int player;  // 1 - игрок, 2 - компьютер

    // Геттеры и сеттеры
    public int getX() { return x; }
    public void setX(int x) { this.x = x; }

    public int getY() { return y; }
    public void setY(int y) { this.y = y; }

    public int getPlayer() { return player; }
    public void setPlayer(int player) { this.player = player; }
}