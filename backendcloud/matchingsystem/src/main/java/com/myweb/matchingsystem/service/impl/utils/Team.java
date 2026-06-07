package com.myweb.matchingsystem.service.impl.utils;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Team {
    private List<Player> players = new ArrayList<>();
    private Integer avgRating;
    private String difficulty;
    private String gameMode;
    private Integer waitingTime;

    public Team(String difficulty, String gameMode) {
        this.difficulty = difficulty;
        this.gameMode = gameMode;
        this.waitingTime = 0;
        this.avgRating = 0;
    }

    public void addPlayer(Player player) {
        players.add(player);
        calculateAvgRating();
    }

    public void removePlayer(Player player) {
        players.remove(player);
        calculateAvgRating();
    }

    public void calculateAvgRating() {
        if (players.isEmpty()) {
            this.avgRating = 0;
            return;
        }
        int sum = 0;
        for (Player p : players) {
            sum += p.getRating();
        }
        this.avgRating = sum / players.size();
    }

    public int size() {
        return players.size();
    }

    public void increaseWaitingTime() {
        this.waitingTime++;
        for (Player p : players) {
            p.setWaitingTime(p.getWaitingTime() + 1);
        }
    }
}
