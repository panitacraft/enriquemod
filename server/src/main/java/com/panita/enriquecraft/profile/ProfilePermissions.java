package com.panita.enriquecraft.profile;

import com.panita.enriquecraft.Enriquecraft;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;

/** What a player may do with their profile, asked of the permission manager. */
public final class ProfilePermissions {

    /** A prank level change that ignores the wait between changes. */
    public static final String PRANK_BYPASS = Enriquecraft.MOD_ID + ".profile.prank.bypass";

    /** Refreshing the profile of another player. */
    public static final String REFRESH_OTHERS = Enriquecraft.MOD_ID + ".profile.refresh.others";

    private ProfilePermissions() {
    }

    /** Game masters when the permission manager does not decide; it also lets them skip the wait, since it is theirs to spend. */
    public static boolean canRefreshOthers(CommandSourceStack source) {
        return Permissions.check(source, REFRESH_OTHERS, PermissionLevel.GAMEMASTERS);
    }

    public static boolean canBypassPrankCooldown(ServerPlayer player) {
        return Permissions.check(player, PRANK_BYPASS, PermissionLevel.ADMINS);
    }
}
