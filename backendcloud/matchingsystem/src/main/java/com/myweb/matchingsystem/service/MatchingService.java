package com.myweb.matchingsystem.service;

public interface MatchingService {
    String addPlayer(Integer userId, Integer rating, String difficulty);
    String addPlayer(Integer userId, Integer rating, String difficulty, String gameMode);
    String removePlayer(Integer userId);
}
