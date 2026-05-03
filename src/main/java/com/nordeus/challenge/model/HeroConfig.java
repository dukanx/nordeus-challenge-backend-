package com.nordeus.challenge.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Everything the client needs to initialize and level up the hero.
 *
 * Stats at level N:
 *   hp      = baseHp      + hpPerLevel      * (N - 1)
 *   attack  = baseAttack  + attackPerLevel  * (N - 1)
 *   defense = baseDefense + defensePerLevel * (N - 1)
 *   magic   = baseMagic   + magicPerLevel   * (N - 1)
 *
 * xpThresholds[i] = total XP needed to reach level (i + 2)
 *   e.g. xpThresholds[0] = 80  → need 80 XP total to reach level 2
 *        xpThresholds[1] = 180 → need 180 XP total to reach level 3
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HeroConfig {
    private int baseHp;
    private int baseAttack;
    private int baseDefense;
    private int baseMagic;

    private int hpPerLevel;
    private int attackPerLevel;
    private int defensePerLevel;
    private int magicPerLevel;

    /** XP thresholds to reach level 2, 3, 4, 5 */
    private List<Integer> xpThresholds;

    /** The hero's starting moves (always available, not learned) */
    private List<Move> defaultMoves;
}
