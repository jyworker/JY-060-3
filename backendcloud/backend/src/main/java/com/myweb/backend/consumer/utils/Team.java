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
public class Team {
    private Integer teamId;
    private List<User> players = new ArrayList<>();
    private Integer avgRating;
    private String teamColor;

    public Team(Integer teamId) {
        this.teamId = teamId;
    }

    public void addPlayer(User user) {
        players.add(user);
        calculateAvgRating();
    }

    public void calculateAvgRating() {
        if (players.isEmpty()) {
            this.avgRating = 0;
            return;
        }
        int sum = 0;
        for (User u : players) {
            sum += u.getRating();
        }
        this.avgRating = sum / players.size();
    }

    public boolean containsUser(Integer userId) {
        for (User u : players) {
            if (u.getId().equals(userId)) {
                return true;
            }
        }
        return false;
    }

    public int size() {
        return players.size();
    }
}
