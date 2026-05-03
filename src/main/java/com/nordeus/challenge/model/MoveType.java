package com.nordeus.challenge.model;

public enum MoveType {
    /** Scales off Attack, reduced by target's Defense */
    PHYSICAL,
    /** Scales off Magic, bypasses Defense entirely */
    MAGIC,
    /** No damage — heals, buffs, or debuffs only */
    STATUS
}
