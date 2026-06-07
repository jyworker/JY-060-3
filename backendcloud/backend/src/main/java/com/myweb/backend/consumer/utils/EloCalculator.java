package com.myweb.backend.consumer.utils;

import com.myweb.backend.pojo.User;

import java.util.HashMap;
import java.util.Map;

public class EloCalculator {

    private static final int K_FACTOR = 32;
    private static final int TEAM_K_FACTOR = 24;

    public static class EloResult {
        private Integer userId;
        private Integer oldRating;
        private Integer newRating;
        private Integer change;

        public EloResult(Integer userId, Integer oldRating, Integer newRating, Integer change) {
            this.userId = userId;
            this.oldRating = oldRating;
            this.newRating = newRating;
            this.change = change;
        }

        public Integer getUserId() {
            return userId;
        }

        public Integer getOldRating() {
            return oldRating;
        }

        public Integer getNewRating() {
            return newRating;
        }

        public Integer getChange() {
            return change;
        }
    }

    public static Map<Integer, EloResult> calculate1v1(User a, User b, String loser) {
        Map<Integer, EloResult> results = new HashMap<>();

        double expectedA = 1.0 / (1 + Math.pow(10, (b.getRating() - a.getRating()) / 400.0));
        double expectedB = 1.0 / (1 + Math.pow(10, (a.getRating() - b.getRating()) / 400.0));

        double scoreA = "B".equals(loser) ? 1.0 : 0.0;
        double scoreB = "A".equals(loser) ? 1.0 : 0.0;

        int changeA = (int) Math.round(K_FACTOR * (scoreA - expectedA));
        int changeB = (int) Math.round(K_FACTOR * (scoreB - expectedB));

        results.put(a.getId(), new EloResult(a.getId(), a.getRating(), a.getRating() + changeA, changeA));
        results.put(b.getId(), new EloResult(b.getId(), b.getRating(), b.getRating() + changeB, changeB));

        return results;
    }

    public static Map<Integer, EloResult> calculateTeam(Team teamA, Team teamB, Integer loserTeamId) {
        Map<Integer, EloResult> results = new HashMap<>();

        int avgA = teamA.getAvgRating();
        int avgB = teamB.getAvgRating();

        double expectedA = 1.0 / (1 + Math.pow(10, (avgB - avgA) / 400.0));
        double expectedB = 1.0 / (1 + Math.pow(10, (avgA - avgB) / 400.0));

        double scoreA = loserTeamId == 2 ? 1.0 : 0.0;
        double scoreB = loserTeamId == 1 ? 1.0 : 0.0;

        double baseChangeA = TEAM_K_FACTOR * (scoreA - expectedA);
        double baseChangeB = TEAM_K_FACTOR * (scoreB - expectedB);

        for (User user : teamA.getPlayers()) {
            double personalFactor = 1.0 + (user.getRating() - avgA) / 1000.0;
            int change = (int) Math.round(baseChangeA * personalFactor);
            change = Math.max(-50, Math.min(50, change));
            results.put(user.getId(), new EloResult(user.getId(), user.getRating(), user.getRating() + change, change));
        }

        for (User user : teamB.getPlayers()) {
            double personalFactor = 1.0 + (user.getRating() - avgB) / 1000.0;
            int change = (int) Math.round(baseChangeB * personalFactor);
            change = Math.max(-50, Math.min(50, change));
            results.put(user.getId(), new EloResult(user.getId(), user.getRating(), user.getRating() + change, change));
        }

        return results;
    }

    public static Map<Integer, EloResult> calculate(Players players, String loser, Integer loserTeamId) {
        if (players.isTeamMode()) {
            return calculateTeam(players.getTeamA(), players.getTeamB(), loserTeamId);
        } else {
            return calculate1v1(players.getA(), players.getB(), loser);
        }
    }
}
