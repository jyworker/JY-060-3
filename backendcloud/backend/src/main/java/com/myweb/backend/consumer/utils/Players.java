package com.myweb.backend.consumer.utils;

import com.myweb.backend.pojo.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Players {
    private User a;
    private User b;

    private Team teamA;
    private Team teamB;
    private String gameMode = "1v1";

    private Integer enemy_number = 15;

    private boolean[] st = new boolean[3];

    public Players(User a, User b) {
        this.a = a;
        this.b = b;
        this.gameMode = "1v1";
    }

    public Players(Team teamA, Team teamB, String gameMode) {
        this.teamA = teamA;
        this.teamB = teamB;
        this.gameMode = gameMode;
        if (teamA != null && teamA.getPlayers().size() > 0) {
            this.a = teamA.getPlayers().get(0);
        }
        if (teamB != null && teamB.getPlayers().size() > 0) {
            this.b = teamB.getPlayers().get(0);
        }
    }

    public boolean isTeamMode() {
        return "4v4".equals(gameMode) || "2v2".equals(gameMode);
    }

    public List<User> getAllPlayers() {
        List<User> all = new ArrayList<>();
        if (isTeamMode()) {
            if (teamA != null) all.addAll(teamA.getPlayers());
            if (teamB != null) all.addAll(teamB.getPlayers());
        } else {
            if (a != null) all.add(a);
            if (b != null) all.add(b);
        }
        return all;
    }

    public Team getTeamByUserId(Integer userId) {
        if (teamA != null && teamA.containsUser(userId)) {
            return teamA;
        }
        if (teamB != null && teamB.containsUser(userId)) {
            return teamB;
        }
        return null;
    }

    public Integer getTeamIdByUserId(Integer userId) {
        if (teamA != null && teamA.containsUser(userId)) {
            return 1;
        }
        if (teamB != null && teamB.containsUser(userId)) {
            return 2;
        }
        return 0;
    }

    public boolean isSameTeam(Integer userId1, Integer userId2) {
        Integer team1 = getTeamIdByUserId(userId1);
        Integer team2 = getTeamIdByUserId(userId2);
        return team1 != 0 && team1.equals(team2);
    }
}
