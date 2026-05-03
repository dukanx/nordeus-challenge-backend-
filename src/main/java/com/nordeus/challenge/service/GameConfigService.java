package com.nordeus.challenge.service;

import com.nordeus.challenge.model.*;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Central game config (monsters, moves, hero stats).
 * Hardcoded for the challenge; easily replaceable with DB/YAML.
 */
@Service
public class GameConfigService {

    private final Map<String, Monster> monstersById = new LinkedHashMap<>();
    private List<String> encounterOrder;
    private HeroConfig heroConfig;

    public GameConfigService() {
        initMonsters();
        initHero();
    }

    // =========================
    // INIT
    // =========================

    private void initMonsters() {

        // ---- Knight moves (used for hero config later)
        Move slash = move("slash", "Slash",
                "A precise sword strike. Moderate physical damage.",
                MoveType.PHYSICAL, 1.2, 0, 0, List.of(), null);

        Move shieldUp = move("shield_up", "Shield Up",
                "Raise your shield. Boosts Defense by 50% for 2 turns.",
                MoveType.STATUS, 0, 0, 0,
                List.of(selfBuff(StatType.DEFENSE, 0.5, 2)), null);

        Move battleCry = move("battle_cry", "Battle Cry",
                "A rallying war cry. Boosts Attack by 50% for 2 turns.",
                MoveType.STATUS, 0, 0, 0,
                List.of(selfBuff(StatType.ATTACK, 0.5, 2)), null);

        Move secondWind = move("second_wind", "Second Wind",
                "Restore HP based on Magic.",
                MoveType.STATUS, 0, 1.2, 0, List.of(), null);

        // ---- Witch (magic, early game)
        Move shadowBolt = move("shadow_bolt", "Shadow Bolt",
                "Heavy magic damage.",
                MoveType.MAGIC, 1.3, 0, 0, List.of(), "witch");

        Move drainLife = move("drain_life", "Drain Life",
                "Damage + heal.",
                MoveType.MAGIC, 0.6, 0.6, 0, List.of(), "witch");

        Move curse = move("curse", "Curse",
                "Reduces Attack.",
                MoveType.STATUS, 0, 0, 0,
                List.of(opponentDebuff(StatType.ATTACK, -0.4, 2)), "witch");

        Move darkPact = move("dark_pact", "Dark Pact",
                "Boost Magic at HP cost.",
                MoveType.STATUS, 0, 0, 0.12,
                List.of(selfBuff(StatType.MAGIC, 0.4, 2)), "witch");

        // ---- Goblin Warrior (physical)
        Move rustyBlade = move("rusty_blade", "Rusty Blade",
                "Physical attack.",
                MoveType.PHYSICAL, 1.0, 0, 0, List.of(), "goblin_warrior");

        Move dirtyKick = move("dirty_kick", "Dirty Kick",
                "Damage + reduce Defense.",
                MoveType.PHYSICAL, 0.6, 0, 0,
                List.of(opponentDebuff(StatType.DEFENSE, -0.4, 2)), "goblin_warrior");

        Move frenzy = move("frenzy", "Frenzy",
                "Boost Attack.",
                MoveType.STATUS, 0, 0, 0,
                List.of(selfBuff(StatType.ATTACK, 0.4, 2)), "goblin_warrior");

        Move headbutt = move("headbutt", "Headbutt",
                "Heavy damage.",
                MoveType.PHYSICAL, 1.5, 0, 0, List.of(), "goblin_warrior");

        // ---- Giant Spider (tanky + debuffs)
        Move bite = move("bite", "Bite",
                "Physical attack.",
                MoveType.PHYSICAL, 1.0, 0, 0, List.of(), "giant_spider");

        Move webThrow = move("web_throw", "Web Throw",
                "Damage + reduce Defense.",
                MoveType.PHYSICAL, 0.5, 0, 0,
                List.of(opponentDebuff(StatType.DEFENSE, -0.4, 2)), "giant_spider");

        Move pounce = move("pounce", "Pounce",
                "Heavy damage.",
                MoveType.PHYSICAL, 1.5, 0, 0, List.of(), "giant_spider");

        Move skitter = move("skitter", "Skitter",
                "Boost Defense.",
                MoveType.STATUS, 0, 0, 0,
                List.of(selfBuff(StatType.DEFENSE, 0.5, 2)), "giant_spider");

        // ---- Dragon (mixed, strong)
        Move flameBreath = move("flame_breath", "Flame Breath",
                "Heavy magic damage.",
                MoveType.MAGIC, 1.4, 0, 0, List.of(), "dragon");

        Move clawSwipe = move("claw_swipe", "Claw Swipe",
                "Physical attack.",
                MoveType.PHYSICAL, 1.0, 0, 0, List.of(), "dragon");

        Move intimidate = move("intimidate", "Intimidate",
                "Reduce Attack.",
                MoveType.STATUS, 0, 0, 0,
                List.of(opponentDebuff(StatType.ATTACK, -0.4, 2)), "dragon");

        Move dragonScales = move("dragon_scales", "Dragon Scales",
                "Boost Defense.",
                MoveType.STATUS, 0, 0, 0,
                List.of(selfBuff(StatType.DEFENSE, 0.5, 2)), "dragon");

        // ---- Goblin Mage (late game, magic)
        Move firebolt = move("firebolt", "Firebolt",
                "Magic damage.",
                MoveType.MAGIC, 1.0, 0, 0, List.of(), "goblin_mage");

        Move arcaneSurge = move("arcane_surge", "Arcane Surge",
                "Boost Magic.",
                MoveType.STATUS, 0, 0, 0,
                List.of(selfBuff(StatType.MAGIC, 0.4, 2)), "goblin_mage");

        Move manaDrain = move("mana_drain", "Mana Drain",
                "Damage + reduce Magic.",
                MoveType.MAGIC, 0.6, 0, 0,
                List.of(opponentDebuff(StatType.MAGIC, -0.4, 2)), "goblin_mage");

        Move hexShield = move("hex_shield", "Hex Shield",
                "Boost Defense.",
                MoveType.STATUS, 0, 0, 0,
                List.of(selfBuff(StatType.DEFENSE, 0.5, 2)), "goblin_mage");

        // ---- Monsters
        monstersById.put("witch", new Monster("witch", "Witch",
                55, 8, 6, 11, 60,
                List.of(shadowBolt, drainLife, curse, darkPact)));

        monstersById.put("goblin_warrior", new Monster("goblin_warrior", "Goblin Warrior",
                90, 15, 12, 5, 85,
                List.of(rustyBlade, dirtyKick, frenzy, headbutt)));

        monstersById.put("giant_spider", new Monster("giant_spider", "Giant Spider",
                100, 14, 12, 6, 110,
                List.of(bite, webThrow, pounce, skitter)));

        monstersById.put("dragon", new Monster("dragon", "Dragon",
                130, 17, 14, 18, 140,
                List.of(flameBreath, clawSwipe, intimidate, dragonScales)));

        monstersById.put("goblin_mage", new Monster("goblin_mage", "Goblin Mage",
                110, 10, 12, 18, 180,
                List.of(firebolt, arcaneSurge, manaDrain, hexShield)));

        encounterOrder = List.of(
                "witch", "goblin_warrior", "giant_spider", "dragon", "goblin_mage"
        );

        // store hero moves for later reuse
        this.heroMoves = List.of(slash, shieldUp, battleCry, secondWind);
    }

    private List<Move> heroMoves;

    private void initHero() {
        heroConfig = new HeroConfig(
                100, 12, 10, 10,
                15, 3, 2, 2,
                List.of(80, 180, 320, 500),
                heroMoves
        );
    }

    // =========================
    // PUBLIC API
    // =========================

    public RunConfigResponse getRunConfig() {
        return new RunConfigResponse(
                heroConfig,
                new ArrayList<>(monstersById.values()),
                encounterOrder
        );
    }

    public Monster getMonsterById(String id) {
        Monster monster = monstersById.get(id);
        if (monster == null) {
            throw new IllegalArgumentException("Unknown monster id: " + id);
        }
        return monster;
    }

    // =========================
    // HELPERS
    // =========================

    private Move move(String id, String name, String desc, MoveType type,
                      double damage, double heal, double hpCost,
                      List<StatEffect> effects, String source) {
        return new Move(id, name, desc, type, damage, heal, hpCost, effects, source);
    }

    private StatEffect selfBuff(StatType stat, double delta, int duration) {
        return new StatEffect(EffectTarget.SELF, stat, delta, duration);
    }

    private StatEffect opponentDebuff(StatType stat, double delta, int duration) {
        return new StatEffect(EffectTarget.OPPONENT, stat, delta, duration);
    }
}