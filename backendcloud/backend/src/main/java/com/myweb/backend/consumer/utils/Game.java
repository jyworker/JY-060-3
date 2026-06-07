package com.myweb.backend.consumer.utils;

import java.util.Random;

public class Game extends Thread{
    private Integer rows;
    private Integer cols;
    private Integer inner_walls_count;
    private Integer inner_water_count;
    int[][] g;

    private Players players;
    private String gameMode;
    private String status = "playing";
    private Integer loserTeamId = 0;

    public Game(Integer rows, Integer cols, Integer inner_walls_count, Integer inner_water_count) {
        this.rows = rows;
        this.cols = cols;
        this.inner_walls_count = inner_walls_count;
        this.inner_water_count = inner_water_count;
        this.g = new int[this.rows + 1][this.cols + 1];
        this.gameMode = "1v1";
    }

    public void setPlayers(Players players) {
        this.players = players;
        if (players != null) {
            this.gameMode = players.getGameMode();
        }
    }

    public void create_water_wall_map() {
        //水
        Random random = new Random();
        for (int i = 0; i < this.inner_water_count; i ++ ) {
            for (int j = 0; j < 1000; j ++ ) {
                int r = random.nextInt(this.rows);
                int c = random.nextInt(this.cols);
                if (this.g[r][c] != 0) continue;
                if (r == this.rows - 1 && c ==  Math.floor((this.cols / 2)) || r == 0 && c == 0 || r == 0 && c == Math.floor(this.cols / 2) || r == 0 && c == this.cols - 1) continue;
                if (r == this.rows - 1 && c == Math.floor(this.cols / 2) - 1|| r == this.rows - 1 && c == Math.floor(this.cols / 2) + 1) continue;
                g[r][c] = 1;
                break;
            }
        }
        for (int i = 0; i < this.inner_walls_count; i ++ ) {
            for (int j = 0; j < 1000; j ++ ) {
                int r = random.nextInt(this.rows);
                int c = random.nextInt(this.cols);
                if (this.g[r][c] != 0) continue;
                if (r == this.rows - 1 && c ==  Math.floor((this.cols / 2)) || r == 0 && c == 0 || r == 0 && c == Math.floor(this.cols / 2) || r == 0 && c == this.cols - 1) continue;
                if (r == this.rows - 1 && c == Math.floor(this.cols / 2) - 1|| r == this.rows - 1 && c == Math.floor(this.cols / 2) + 1) continue;
                g[r][c] = 2;
                break;
            }
        }
    }

    public boolean isFriendlyFire(Integer attackerId, Integer targetId) {
        if (players == null || !players.isTeamMode()) {
            return false;
        }
        return players.isSameTeam(attackerId, targetId);
    }

    public boolean canDamage(Integer attackerId, Integer targetId) {
        return !isFriendlyFire(attackerId, targetId);
    }

    public Integer getTeamIdByUserId(Integer userId) {
        if (players == null) return 0;
        return players.getTeamIdByUserId(userId);
    }

    public boolean isTeamMode() {
        return players != null && players.isTeamMode();
    }

    public String getGameMode() {
        return gameMode;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setLoserTeamId(Integer loserTeamId) {
        this.loserTeamId = loserTeamId;
    }

    public Integer getLoserTeamId() {
        return loserTeamId;
    }

    public Players getPlayers() {
        return players;
    }

    public int[][] getG() {
        return g;
    }

}
