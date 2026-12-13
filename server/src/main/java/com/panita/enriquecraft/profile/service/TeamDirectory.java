package com.panita.enriquecraft.profile.service;

import com.panita.enriquecraft.core.ui.UiMenu;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

/**
 * What a profile shows of the team a player is in. Teams belong to a module that loads after this one, which says how to find a team
 * and how to show it ({@link ProfileService#useTeams}); until then no player is in a team.
 */
public interface TeamDirectory {

    /**
     * A team as a profile names it.
     *
     * @param id      what picks the team
     * @param name    what players read
     * @param color   the color of the team, as an RGB value
     * @param emblem  the emblem of the team
     */
    record Badge(String id, String name, int color, EmblemView emblem) {
    }

    /** The team of the player with this Minecraft name, who may not be online. */
    Optional<Badge> teamOf(String playerName);

    /**
     * Shows the team to the viewer.
     *
     * @param back the screen the viewer returns to, or null for none
     */
    void open(ServerPlayer viewer, String teamId, UiMenu back);

    /** No teams. */
    TeamDirectory NONE = new TeamDirectory() {
        @Override
        public Optional<Badge> teamOf(String playerName) {
            return Optional.empty();
        }

        @Override
        public void open(ServerPlayer viewer, String teamId, UiMenu back) {
        }
    };
}
