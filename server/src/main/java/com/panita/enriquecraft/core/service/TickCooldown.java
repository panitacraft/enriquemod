package com.panita.enriquecraft.staff.service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Makes a staff member wait between two uses of a wand. A swing sends one attack for each click, so without it a held
 * button would send the same command to LuckPerms every few ticks. Server thread only; holds one number for each staff
 * member who has used a wand.
 */
public final class WandCooldown {

    private final Map<UUID, Long> lastUse = new HashMap<>();

    /**
     * Records a use at this tick when the wait is over.
     *
     * @param tick          the current game tick
     * @param cooldownTicks how many ticks must have passed since the last use
     * @return whether the use is allowed
     */
    public boolean tryUse(UUID staff, long tick, long cooldownTicks) {
        Long last = lastUse.get(staff);
        if (last != null && tick - last < cooldownTicks) {
            return false;
        }
        lastUse.put(staff, tick);
        return true;
    }
}
