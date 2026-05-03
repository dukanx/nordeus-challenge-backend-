package com.nordeus.challenge.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a stat modifier applied by a move.
 *
 * Example: Shield Up applies { SELF, DEFENSE, +0.5, 2 }
 *          → multiplies Defense by (1 + 0.5) = 1.5x for 2 turns
 *
 * Example: Curse applies { OPPONENT, ATTACK, -0.4, 2 }
 *          → multiplies target Attack by (1 - 0.4) = 0.6x for 2 turns
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatEffect {
    /** Who is affected by this stat change */
    private EffectTarget target;
    /** Which stat is modified */
    private StatType stat;
    /** Fractional delta: +0.5 = +50%, -0.4 = -40% */
    private double multiplierDelta;
    /** How many turns the effect lasts */
    private int duration;
}
