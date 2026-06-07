package com.myweb.backend.controller.pkmatch;

import com.myweb.backend.service.pkmatch.StartPkMatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
public class StartPkMatchController {
    @Autowired
    private StartPkMatchService startPkMatchService;

    @PostMapping("/api/pkmatch/start/game/")
    public String startGame(@RequestParam MultiValueMap<String, String> data) {
        String gameMode = data.getFirst("game_mode");
        if (gameMode == null) {
            gameMode = "1v1";
        }

        String difficulty = Objects.requireNonNull(data.getFirst("difficulty"));

        if ("1v1".equals(gameMode)) {
            Integer aId = Integer.parseInt(Objects.requireNonNull(data.getFirst("a_id")));
            Integer bId = Integer.parseInt(Objects.requireNonNull(data.getFirst("b_id")));
            return startPkMatchService.startGame(aId, bId, difficulty);
        } else {
            String teamAIdsStr = data.getFirst("team_a_ids");
            String teamBIdsStr = data.getFirst("team_b_ids");

            List<Integer> teamAIds = parseIds(teamAIdsStr);
            List<Integer> teamBIds = parseIds(teamBIdsStr);

            return startPkMatchService.startTeamGame(teamAIds, teamBIds, difficulty, gameMode);
        }
    }

    private List<Integer> parseIds(String idsStr) {
        if (idsStr == null || idsStr.isEmpty()) {
            return new ArrayList<>();
        }
        return Arrays.stream(idsStr.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Integer::parseInt)
                .collect(Collectors.toList());
    }
}
