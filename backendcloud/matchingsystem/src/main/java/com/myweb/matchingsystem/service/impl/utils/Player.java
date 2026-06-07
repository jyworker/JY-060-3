package com.myweb.matchingsystem.service.impl.utils;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Player {
    private Integer userId;
    private Integer rating;
    private Integer waitingTime;
    private String difficulty;
    private String gameMode;

    public Player(Integer userId, Integer rating, Integer waitingTime, String difficulty) {
        this.userId = userId;
        this.rating = rating;
        this.waitingTime = waitingTime;
        this.difficulty = difficulty;
        this.gameMode = "1v1";
    }
}
