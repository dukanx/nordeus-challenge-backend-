package com.nordeus.challenge.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Represents a move (damage, heal, buffs/debuffs).
 * Formulas are handled in combat logic.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Move {

    private String id;
    private String name;
    private String description;
    private MoveType type;

    // multipliers allow flexible balancing without changing code
    private double damageMultiplier;
    private double healMultiplier;

    private double selfHpCostFraction;

    private List<StatEffect> statEffects;

    // null = hero default move, otherwise monster source
    private String sourceMonster;
}