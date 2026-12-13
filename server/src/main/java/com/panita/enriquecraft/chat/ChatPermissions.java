package com.panita.enriquecraft.chat;

import com.panita.enriquecraft.Enriquecraft;
import com.panita.enriquecraft.chat.text.ChatCapability;
import com.panita.enriquecraft.core.framework.permission.Permissions;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;

import java.util.EnumSet;
import java.util.Set;
import java.util.function.Predicate;

/** What a player may do in chat, asked of the permission manager. The channels have their own nodes, in the config. */
public final class ChatPermissions {

    private static final String ROOT = Enriquecraft.MOD_ID + ".chat.nick";

    /** Colors and styles in a nickname. */
    public static final String NICK_COLOR = ROOT + ".color";
    /** A nickname change that ignores the wait between changes. */
    public static final String NICK_BYPASS = ROOT + ".bypass";
    /** Changing the nickname of another player. */
    public static final String NICK_OTHERS = ROOT + ".others";

    /** Never showing as AFK. Nobody has it unless the permission manager grants it. */
    public static final String AFK_BYPASS = Enriquecraft.MOD_ID + ".chat.afk.bypass";

    /** Being exempt from /ignore: nobody can ignore them, so a warning from staff always arrives. */
    public static final String IGNORE_EXEMPT = Enriquecraft.MOD_ID + ".chat.ignore.exempt";

    private ChatPermissions() {
    }

    public static boolean canBypassAfk(ServerPlayer player) {
        return Permissions.check(player, AFK_BYPASS, false);
    }

    /** Game masters when the permission manager does not decide, the staff who need to be heard. */
    public static boolean isIgnoreExempt(ServerPlayer player) {
        return Permissions.check(player.createCommandSourceStack(), IGNORE_EXEMPT, PermissionLevel.GAMEMASTERS);
    }

    public static Set<ChatCapability> capabilitiesOf(ServerPlayer player) {
        Set<ChatCapability> granted = EnumSet.noneOf(ChatCapability.class);
        for (ChatCapability capability : ChatCapability.values()) {
            if (Permissions.check(player, capability.node(), capability.fallback())) {
                granted.add(capability);
            }
        }
        return granted;
    }

    public static boolean canColorNickname(CommandSourceStack source) {
        return Permissions.check(source, NICK_COLOR, PermissionLevel.ADMINS);
    }

    public static boolean canBypassNicknameRules(CommandSourceStack source) {
        return Permissions.check(source, NICK_BYPASS, PermissionLevel.ADMINS);
    }

    /** Changing the nickname of another player, as a requirement of a command, which the game and the permission managers recognize. */
    public static Predicate<CommandSourceStack> changeOthersNickname() {
        return Permissions.require(NICK_OTHERS, PermissionLevel.ADMINS);
    }
}
