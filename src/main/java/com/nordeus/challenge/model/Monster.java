package com.nordeus.challenge.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Monster {
    private String id;
    private String name;
    private int maxHp;
    private int attack;
    private int defense;
    private int magic;
    private int xpReward;
    private List<Move> moves;
}
