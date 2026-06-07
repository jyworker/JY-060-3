package com.myweb.backend.service.pkmatch;

import java.util.List;

public interface StartPkMatchService {
    String startGame(Integer aId, Integer bId, String difficulty);
    String startTeamGame(List<Integer> teamAIds, List<Integer> teamBIds, String difficulty, String gameMode);
}
