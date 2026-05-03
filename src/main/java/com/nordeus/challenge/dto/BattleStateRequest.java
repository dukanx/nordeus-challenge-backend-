package com.nordeus.challenge.dto;

import com.nordeus.challenge.model.StatType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Sent by the client to POST /api/monster-move.
 *
 * Contains the full current battle state so the server can make
 * a situational decision without storing any session data.
 *
 * Active buffs represent currently applied stat modifications.
 * The client tracks buff durations and removes them when expired.
 *
 * Example payload:
 * {
 *   "monsterId": "witch",
 *   "monsterCurrentHp": 55,
 *   "monsterMaxHp": 80,
 *   "monsterBaseAttack": 8,
 *   "monsterBaseDefense": 6,
 *   "monsterBaseMagic": 22,
 *   "monsterActiveBuffs": [
 *     { "stat": "MAGIC", "multiplierDelta": 0.6, "turnsRemaining": 1 }
 *   ],
 *   "heroCurrentHp": 70,
 *   "heroMaxHp": 100,
 *   "heroBaseAttack": 12,
 *   "heroBaseDefense": 10,
 *   "heroBaseMagic": 10,
 *   "heroActiveBuffs": [],
 *   "turnNumber": 3
 * }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BattleStateRequest {
    private String monsterId;

    private int monsterCurrentHp;
    private int monsterMaxHp;
    private int monsterBaseAttack;
    private int monsterBaseDefense;
    private int monsterBaseMagic;
    private List<ActiveBuff> monsterActiveBuffs;

    private int heroCurrentHp;
    private int heroMaxHp;
    private int heroBaseAttack;
    private int heroBaseDefense;
    private int heroBaseMagic;
    private List<ActiveBuff> heroActiveBuffs;

    private int turnNumber;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ActiveBuff {
        private StatType stat;
        /** Positive = buff, negative = debuff */
        private double multiplierDelta;
        private int turnsRemaining;
    }
}
