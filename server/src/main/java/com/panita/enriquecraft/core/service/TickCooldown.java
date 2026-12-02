package com.panita.enriquecraft.core.service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Makes a player wait between two uses of something, counted in game ticks (20 to a second). Server thread only; holds one number
 * for each player who has used it.
 */
public final class TickCooldown {

    public static final int TICKS_PER_SECOND = 20;

    private final Map<UUID, Long> lastUse = new HashMap<>();

    /**
     * Records a use at this tick when the wait is over. A refused use does not restart the wait.
     *
     * @param tick          the current game tick
     * @param cooldownTicks how many ticks must have passed since the last allowed use
     * @return whether the use is allowed
     */
    public boolean tryUse(UUID player, long tick, long cooldownTicks) {
        Long last = lastUse.get(player);
        if (last != null && tick - last < cooldownTicks) {
            return false;
        }
        lastUse.put(player, tick);
        return true;
    }

    /** {@link #tryUse} for a wait given in seconds. */
    public boolean tryUseSeconds(UUID player, long tick, int cooldownSeconds) {
        return tryUse(player, tick, (long) cooldownSeconds * TICKS_PER_SECOND);
    }
}
