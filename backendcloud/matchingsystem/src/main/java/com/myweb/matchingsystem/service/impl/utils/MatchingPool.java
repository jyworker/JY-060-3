package com.myweb.matchingsystem.service.impl.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

@Component
public class MatchingPool extends Thread{

    private ReentrantLock lock = new ReentrantLock();
    private static List<Player> soloPlayers = new ArrayList<>();
    private static List<Team> formingTeams = new ArrayList<>();
    private static List<Team> waitingTeams = new ArrayList<>();

    private static final int TEAM_SIZE = 4;
    private static final int MMR_THRESHOLD_BASE = 50;
    private static final int MMR_THRESHOLD_PER_SECOND = 10;

    private static RestTemplate restTemplate;
    private static final String startGameUrl = "http://127.0.0.1:4000/api/pkmatch/start/game/";
    @Autowired
    public void setRestTemplate(RestTemplate restTemplate) {
        MatchingPool.restTemplate = restTemplate;
    }

    public void addPlayer(Integer userId, Integer rating, String difficulty) {
        addPlayer(userId, rating, difficulty, "1v1");
    }

    public void addPlayer(Integer userId, Integer rating, String difficulty, String gameMode) {
        lock.lock();
        try {
            Player player = new Player(userId, rating, 0, difficulty);
            player.setGameMode(gameMode);
            if ("4v4".equals(gameMode)) {
                soloPlayers.add(player);
            } else {
                soloPlayers.add(player);
            }
        } finally {
            lock.unlock();
        }
    }

    public void removePlayer(Integer userId) {
        lock.lock();
        try {
            List<Player> newSoloPlayers = new ArrayList<>();
            for (Player player : soloPlayers) {
                if (!player.getUserId().equals(userId)) {
                    newSoloPlayers.add(player);
                }
            }
            soloPlayers = newSoloPlayers;

            List<Team> newFormingTeams = new ArrayList<>();
            for (Team team : formingTeams) {
                List<Player> remainingPlayers = new ArrayList<>();
                for (Player p : team.getPlayers()) {
                    if (!p.getUserId().equals(userId)) {
                        remainingPlayers.add(p);
                    }
                }
                if (!remainingPlayers.isEmpty()) {
                    team.setPlayers(remainingPlayers);
                    team.calculateAvgRating();
                    newFormingTeams.add(team);
                }
            }
            formingTeams = newFormingTeams;

            List<Team> newWaitingTeams = new ArrayList<>();
            for (Team team : waitingTeams) {
                boolean found = false;
                for (Player p : team.getPlayers()) {
                    if (p.getUserId().equals(userId)) {
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    newWaitingTeams.add(team);
                }
            }
            waitingTeams = newWaitingTeams;
        } finally {
            lock.unlock();
        }
    }

    private void increaseWaitingTime() {
        for (Player player : soloPlayers) {
            player.setWaitingTime(player.getWaitingTime() + 1);
        }
        for (Team team : formingTeams) {
            team.increaseWaitingTime();
        }
        for (Team team : waitingTeams) {
            team.increaseWaitingTime();
        }
    }

    private boolean checkPlayerMatchTeam(Player player, Team team) {
        int ratingDiff = Math.abs(player.getRating() - team.getAvgRating());
        int threshold = MMR_THRESHOLD_BASE + team.getWaitingTime() * MMR_THRESHOLD_PER_SECOND;
        return ratingDiff <= threshold && player.getDifficulty().equals(team.getDifficulty());
    }

    private boolean checkTeamMatchTeam(Team a, Team b) {
        int ratingDiff = Math.abs(a.getAvgRating() - b.getAvgRating());
        int maxWaitTime = Math.max(a.getWaitingTime(), b.getWaitingTime());
        int threshold = MMR_THRESHOLD_BASE + maxWaitTime * MMR_THRESHOLD_PER_SECOND * 2;
        return ratingDiff <= threshold && a.getDifficulty().equals(b.getDifficulty());
    }

    private void formTeams() {
        List<Player> playersToRemove = new ArrayList<>();

        for (Player player : soloPlayers) {
            if (!"4v4".equals(player.getGameMode())) continue;
            if (playersToRemove.contains(player)) continue;

            boolean added = false;
            for (Team team : formingTeams) {
                if (team.size() < TEAM_SIZE && checkPlayerMatchTeam(player, team)) {
                    team.addPlayer(player);
                    playersToRemove.add(player);
                    added = true;
                    break;
                }
            }

            if (!added) {
                Team newTeam = new Team(player.getDifficulty(), "4v4");
                newTeam.addPlayer(player);
                formingTeams.add(newTeam);
                playersToRemove.add(player);
            }
        }

        soloPlayers.removeAll(playersToRemove);

        List<Team> completeTeams = new ArrayList<>();
        List<Team> incompleteTeams = new ArrayList<>();
        for (Team team : formingTeams) {
            if (team.size() >= TEAM_SIZE) {
                while (team.size() > TEAM_SIZE) {
                    team.getPlayers().remove(team.size() - 1);
                }
                team.calculateAvgRating();
                completeTeams.add(team);
            } else {
                incompleteTeams.add(team);
            }
        }
        formingTeams = incompleteTeams;
        waitingTeams.addAll(completeTeams);
    }

    private void match1v1Players() {
        List<Player> players1v1 = new ArrayList<>();
        for (Player p : soloPlayers) {
            if ("1v1".equals(p.getGameMode())) {
                players1v1.add(p);
            }
        }

        boolean[] used = new boolean[players1v1.size()];
        for (int i = 0; i < players1v1.size(); i++) {
            if (used[i]) continue;
            for (int j = i + 1; j < players1v1.size(); j++) {
                if (used[j]) continue;
                Player a = players1v1.get(i);
                Player b = players1v1.get(j);
                if (a.getUserId().equals(b.getUserId())) {
                    used[j] = true;
                    continue;
                }
                if (checkMatch(a, b)) {
                    used[i] = true;
                    used[j] = true;
                    send1v1Result(a, b);
                    break;
                }
            }
        }

        List<Player> newPlayers = new ArrayList<>();
        for (int i = 0; i < players1v1.size(); i++) {
            if (!used[i]) {
                newPlayers.add(players1v1.get(i));
            }
        }
        for (Player p : soloPlayers) {
            if ("4v4".equals(p.getGameMode())) {
                newPlayers.add(p);
            }
        }
        soloPlayers = newPlayers;
    }

    private boolean checkMatch(Player a, Player b) {
        int rating_minus = Math.abs(a.getRating() - b.getRating());
        int a_time = a.getWaitingTime() * 10;
        int b_time = b.getWaitingTime() * 10;
        return a_time >= rating_minus && b_time >= rating_minus
                && a.getDifficulty().equals(b.getDifficulty());
    }

    private void match4v4Teams() {
        boolean[] used = new boolean[waitingTeams.size()];
        for (int i = 0; i < waitingTeams.size(); i++) {
            if (used[i]) continue;
            for (int j = i + 1; j < waitingTeams.size(); j++) {
                if (used[j]) continue;
                Team a = waitingTeams.get(i);
                Team b = waitingTeams.get(j);
                if (checkTeamMatchTeam(a, b)) {
                    used[i] = true;
                    used[j] = true;
                    send4v4Result(a, b);
                    break;
                }
            }
        }

        List<Team> newWaitingTeams = new ArrayList<>();
        for (int i = 0; i < waitingTeams.size(); i++) {
            if (!used[i]) {
                newWaitingTeams.add(waitingTeams.get(i));
            }
        }
        waitingTeams = newWaitingTeams;
    }

    private void send1v1Result(Player a, Player b) {
        MultiValueMap<String, String> data = new LinkedMultiValueMap<>();
        data.add("a_id", a.getUserId().toString());
        data.add("b_id", b.getUserId().toString());
        data.add("difficulty", a.getDifficulty());
        data.add("game_mode", "1v1");
        restTemplate.postForEntity(startGameUrl, data, String.class);
    }

    private void send4v4Result(Team teamA, Team teamB) {
        MultiValueMap<String, String> data = new LinkedMultiValueMap<>();

        StringBuilder teamAIds = new StringBuilder();
        StringBuilder teamARatings = new StringBuilder();
        for (int i = 0; i < teamA.getPlayers().size(); i++) {
            if (i > 0) {
                teamAIds.append(",");
                teamARatings.append(",");
            }
            teamAIds.append(teamA.getPlayers().get(i).getUserId());
            teamARatings.append(teamA.getPlayers().get(i).getRating());
        }

        StringBuilder teamBIds = new StringBuilder();
        StringBuilder teamBRatings = new StringBuilder();
        for (int i = 0; i < teamB.getPlayers().size(); i++) {
            if (i > 0) {
                teamBIds.append(",");
                teamBRatings.append(",");
            }
            teamBIds.append(teamB.getPlayers().get(i).getUserId());
            teamBRatings.append(teamB.getPlayers().get(i).getRating());
        }

        data.add("team_a_ids", teamAIds.toString());
        data.add("team_a_ratings", teamARatings.toString());
        data.add("team_b_ids", teamBIds.toString());
        data.add("team_b_ratings", teamBRatings.toString());
        data.add("difficulty", teamA.getDifficulty());
        data.add("game_mode", "4v4");
        data.add("team_a_avg_rating", teamA.getAvgRating().toString());
        data.add("team_b_avg_rating", teamB.getAvgRating().toString());

        restTemplate.postForEntity(startGameUrl, data, String.class);
    }

    private void matchPlayers() {
        match1v1Players();
        formTeams();
        match4v4Teams();
    }

    @Override
    public void run() {
        while(true) {
            try {
                Thread.sleep(1000);
                lock.lock();
                try {
                    increaseWaitingTime();
                    matchPlayers();
                } finally {
                    lock.unlock();
                }

            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
