package com.panita.enriquecraft.staff.service;

import net.minecraft.world.level.GameType;

import java.util.Optional;

/**
 * What the game mode wand does to a player: survival and adventure swap. Creative and spectator are left alone, since they are not
 * something a wand put a player in and taking a player out of them would be a surprise.
 */
public final class GameModeToggle {

    private GameModeToggle() {
    }

    /** The mode the wand moves a player to, or empty when the player is in one it does not change. */
    public static Optional<GameType> next(GameType current) {
        return switch (current) {
            case SURVIVAL -> Optional.of(GameType.ADVENTURE);
            case ADVENTURE -> Optional.of(GameType.SURVIVAL);
            case CREATIVE, SPECTATOR -> Optional.empty();
        };
    }
}
