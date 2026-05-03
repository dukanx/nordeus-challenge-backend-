package com.nordeus.challenge.dto;

/**
 * Response from POST /api/monster-move.
 *
 * Returns only the move ID — the client already has the full move
 * data from the config endpoint and can look it up by id.
 * moveName is included as a convenience for logging/debugging.
 */
public record MonsterMoveResponse(String moveId, String moveName) {}
