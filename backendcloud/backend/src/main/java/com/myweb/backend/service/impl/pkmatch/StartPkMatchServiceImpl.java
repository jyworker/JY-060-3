package com.myweb.backend.service.impl.pkmatch;

import com.myweb.backend.consumer.WebSocketServer;
import com.myweb.backend.service.pkmatch.StartPkMatchService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StartPkMatchServiceImpl implements StartPkMatchService {
    @Override
    public String startGame(Integer aId, Integer bId, String difficulty) {
        System.out.println("Start Game 1v1:" + aId + " " + bId);
        WebSocketServer.startGame(aId, bId, difficulty);
        return null;
    }

    @Override
    public String startTeamGame(List<Integer> teamAIds, List<Integer> teamBIds, String difficulty, String gameMode) {
        System.out.println("Start Team Game " + gameMode + ": teamA=" + teamAIds + ", teamB=" + teamBIds);
        WebSocketServer.startTeamGame(teamAIds, teamBIds, difficulty, gameMode);
        return null;
    }
}
