package com.panita.enriquecraft.chat.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.chat.message.AfkView;
import com.panita.enriquecraft.chat.message.ChatMessages;
import com.panita.enriquecraft.chat.service.AfkService;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.core.message.PlayerOnly;
import net.minecraft.commands.CommandSourceStack;

/**
 * {@code /afk}: marks the player as AFK at once, or takes the mark off. Open to everyone. The announcement goes out through the same
 * event as the one the timeout causes.
 */
@CommandSpec(name = "afk", description = ChatMessages.Afk.DESCRIPTION)
public final class AfkCommand implements ModCommand {

    private final PlayerOnly playerOnly;
    private final AfkService afk;
    private final AfkView view;

    public AfkCommand(PlayerOnly playerOnly, AfkService afk, AfkView view) {
        this.playerOnly = playerOnly;
        this.afk = afk;
        this.view = view;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.executes(playerOnly.executes((context, player) -> {
            if (!afk.available(player)) {
                view.unavailable(player);
                return 0;
            }
            afk.toggle(player.getUUID(), player.getYRot(), player.getXRot());
            afk.reportChange(player);
            return 1;
        }));
    }
}
