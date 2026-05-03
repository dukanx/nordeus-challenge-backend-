package com.nordeus.challenge.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Full run configuration returned by GET /api/config.
 * Called once at the start of a run — client caches this.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RunConfigResponse {
    private HeroConfig heroConfig;
    /** All monsters the player may encounter, keyed by id */
    private List<Monster> monsters;
    /** Ordered list of monster IDs — the 5 encounters in sequence */
    private List<String> encounterOrder;
}
