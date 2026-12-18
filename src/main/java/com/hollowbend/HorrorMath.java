package com.hollowbend;

/**
 * Pure game-rule math with no Minecraft imports, so it can be unit-tested without the game.
 * HorrorController and Anomalies call these functions.
 */
public final class HorrorMath {
    public static final int MAX_SANITY = 100;
    public static final int UPDATE_INTERVAL = 5;              // ticks between controller checks
    public static final int TICKS_PER_PHASE = 20 * 60 * 10;   // 10 minutes of play per phase
    public static final int MAX_PHASE = 4;

    private HorrorMath() {
    }

    public static int phaseFor(int totalTicks) {
        return Math.max(0, Math.min(MAX_PHASE, totalTicks / TICKS_PER_PHASE));
    }

    public static int clamp(int sanity) {
        return Math.max(0, Math.min(MAX_SANITY, sanity));
    }

    /** Drops sanity by 1 once every (4 - phase) controller updates, never less often than every 4. */
    public static int drain(int sanity, int ticks, int phase) {
        int drainEvery = Math.max(1, 4 - phase);
        return (ticks / UPDATE_INTERVAL) % drainEvery == 0 ? sanity - 1 : sanity;
    }

    /** Recovers 1 sanity every 40 ticks. Expects ticks to be a multiple of UPDATE_INTERVAL. */
    public static int regenerate(int sanity, int ticks) {
        return ticks % 40 == 0 ? sanity + 1 : sanity;
    }
}
