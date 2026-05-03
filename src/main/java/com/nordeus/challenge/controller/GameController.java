package com.nordeus.challenge.controller;

import com.nordeus.challenge.dto.BattleStateRequest;
import com.nordeus.challenge.dto.MonsterMoveResponse;
import com.nordeus.challenge.model.RunConfigResponse;
import com.nordeus.challenge.service.GameConfigService;
import com.nordeus.challenge.service.MonsterAIService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * The two server endpoints required by the spec.
 *
 * GET  /api/config        — called once at the start of a run
 * POST /api/monster-move  — called after the player makes their move each turn
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class GameController {

    private final GameConfigService configService;
    private final MonsterAIService aiService;

    /**
     * Returns the full run configuration:
     * - Hero base stats and level-up progression
     * - All 5 monsters with their stats and movesets
     * - The encounter order
     *
     * The client calls this once at run start and caches the result.
     */
    @GetMapping("/config")
    public RunConfigResponse getConfig() {
        return configService.getRunConfig();
    }

    /**
     * Receives the current battle state and returns the monster's next move.
     *
     * The server is stateless — the client sends everything needed for
     * the AI to make a situational decision. No session data is stored.
     */
    @PostMapping("/monster-move")
    public MonsterMoveResponse getMonsterMove(@RequestBody BattleStateRequest state) {
        return aiService.selectMonsterMove(state);
    }
}
