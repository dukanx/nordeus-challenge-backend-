package com.nordeus.challenge.service;

import com.nordeus.challenge.dto.BattleStateRequest;
import com.nordeus.challenge.dto.BattleStateRequest.ActiveBuff;
import com.nordeus.challenge.dto.MonsterMoveResponse;
import com.nordeus.challenge.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Simple heuristic AI for selecting monster moves.
 * Uses weighted random based on HP, turn number, and current buffs/debuffs.
 */
@Service
@RequiredArgsConstructor
public class MonsterAIService {

    private final GameConfigService configService;
    private final Random random = new Random();

    public MonsterMoveResponse selectMonsterMove(BattleStateRequest state) {
        Monster monster = configService.getMonsterById(state.getMonsterId());
        List<Move> moves = monster.getMoves();

        double monsterHpRatio = (double) state.getMonsterCurrentHp() / state.getMonsterMaxHp();
        double heroHpRatio    = (double) state.getHeroCurrentHp()    / state.getHeroMaxHp();

        List<ActiveBuff> monsterBuffs = orEmpty(state.getMonsterActiveBuffs());
        List<ActiveBuff> heroBuffs    = orEmpty(state.getHeroActiveBuffs());

        Map<Move, Double> weights = new LinkedHashMap<>();

        for (Move move : moves) {
            double weight = scoreMove(
                    move,
                    state.getTurnNumber(),
                    monsterHpRatio,
                    heroHpRatio,
                    monsterBuffs,
                    heroBuffs
            );

            // small chance for every move (avoids dead options)
            weights.put(move, Math.max(0.01, weight));
        }

        Move chosen = weightedRandom(weights);
        return new MonsterMoveResponse(chosen.getId(), chosen.getName());
    }

    // =========================
    // Scoring logic
    // =========================

    private double scoreMove(Move move, int turnNumber,
                             double monsterHpRatio, double heroHpRatio,
                             List<ActiveBuff> monsterBuffs, List<ActiveBuff> heroBuffs) {

        boolean isDamage = move.getDamageMultiplier() > 0;
        boolean isHeal   = move.getHealMultiplier() > 0 && !isDamage;
        boolean isDrain  = isDamage && move.getHealMultiplier() > 0;
        boolean costsSelfHp = move.getSelfHpCostFraction() > 0;

        boolean hasSelfBuff = hasEffect(move, EffectTarget.SELF, true);
        boolean hasDebuff   = hasEffect(move, EffectTarget.OPPONENT, false);

        double weight = 1.0;

        // damage / drain
        if (isDrain) {
            weight = 2.0;
            if (monsterHpRatio < 0.5) weight += 2.0;
            if (monsterHpRatio < 0.3) weight += 2.0;
        } else if (isDamage) {
            weight = 3.0;
            if (heroHpRatio > 0.65) weight += 1.0;
        }

        // pure heal
        if (isHeal) {
            weight = 0.3;
            if (monsterHpRatio < 0.6) weight += 1.5;
            if (monsterHpRatio < 0.4) weight += 3.0;
            if (monsterHpRatio < 0.2) weight += 3.0;
            if (monsterHpRatio > 0.85) weight = 0.05;
        }

        // buffs
        if (hasSelfBuff && !isDamage) {
            weight = 1.5;
            if (turnNumber == 1) weight += 1.5;

            // avoid stacking same buff
            if (alreadyBuffedSameStat(move, monsterBuffs)) weight = 0.1;

            // don't buff when almost dead
            if (monsterHpRatio < 0.2) weight *= 0.2;
        }

        // debuffs
        if (hasDebuff && !isDamage) {
            weight = 2.0;
            if (turnNumber <= 2) weight += 0.5;

            // avoid redundant debuff
            if (targetAlreadyDebuffed(move, heroBuffs)) weight = 0.15;
        }

        // damage + debuff combo
        if (hasDebuff && isDamage) {
            weight = 2.5;
            if (targetAlreadyDebuffed(move, heroBuffs)) weight = 1.5;
        }

        // risky moves (self HP cost)
        if (costsSelfHp) {
            if (monsterHpRatio < 0.4) weight = 0.02;
            else if (monsterHpRatio > 0.7) weight += 1.5;
        }

        return weight;
    }

    // =========================
    // Helpers
    // =========================

    private boolean hasEffect(Move move, EffectTarget target, boolean positive) {
        return move.getStatEffects().stream().anyMatch(e ->
                e.getTarget() == target &&
                        (positive ? e.getMultiplierDelta() > 0 : e.getMultiplierDelta() < 0)
        );
    }

    // check if same stat buff already exists
    private boolean alreadyBuffedSameStat(Move move, List<ActiveBuff> monsterBuffs) {
        return move.getStatEffects().stream()
                .filter(e -> e.getTarget() == EffectTarget.SELF && e.getMultiplierDelta() > 0)
                .anyMatch(e -> monsterBuffs.stream()
                        .anyMatch(b -> b.getStat() == e.getStat() && b.getMultiplierDelta() > 0));
    }

    // check if target already has same debuff
    private boolean targetAlreadyDebuffed(Move move, List<ActiveBuff> heroBuffs) {
        return move.getStatEffects().stream()
                .filter(e -> e.getTarget() == EffectTarget.OPPONENT && e.getMultiplierDelta() < 0)
                .anyMatch(e -> heroBuffs.stream()
                        .anyMatch(b -> b.getStat() == e.getStat() && b.getMultiplierDelta() < 0));
    }

    private Move weightedRandom(Map<Move, Double> weights) {
        double total = weights.values().stream().mapToDouble(Double::doubleValue).sum();
        double roll  = random.nextDouble() * total;

        double cumulative = 0;
        for (Map.Entry<Move, Double> entry : weights.entrySet()) {
            cumulative += entry.getValue();
            if (roll <= cumulative) return entry.getKey();
        }

        // fallback (edge case)
        return weights.keySet().iterator().next();
    }

    private List<ActiveBuff> orEmpty(List<ActiveBuff> list) {
        return list != null ? list : Collections.emptyList();
    }
}