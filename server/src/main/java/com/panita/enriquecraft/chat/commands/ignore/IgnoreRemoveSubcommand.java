package com.panita.enriquecraft.chat.commands.ignore;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.chat.data.IgnoreEntry;
import com.panita.enriquecraft.chat.message.ChatMessages;
import com.panita.enriquecraft.chat.message.IgnoreView;
import com.panita.enriquecraft.chat.service.IgnoreService;
import com.panita.enriquecraft.compat.ServerCompat;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.CommandSuggestions;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.core.message.PlayerOnly;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import java.util.List;
import java.util.Optional;

/**
 * {@code /ignore remove <player>}: shows a player's messages again. It goes by the name the player was ignored under, which the
 * suggestions list, so it works whether or not that player is online.
 */
@CommandSpec(name = "remove", parent = IgnoreCommand.class, description = ChatMessages.Ignore.REMOVE_DESCRIPTION)
public final class IgnoreRemoveSubcommand implements ModCommand {

    private static final String PLAYER_ARGUMENT = "player";

    private final PlayerOnly playerOnly;
    private final IgnoreService ignores;
    private final IgnoreView view;

    public IgnoreRemoveSubcommand(PlayerOnly playerOnly, IgnoreService ignores, IgnoreView view) {
        this.playerOnly = playerOnly;
        this.ignores = ignores;
        this.view = view;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(Commands.argument(PLAYER_ARGUMENT, ServerCompat.get().wordArgument())
                .suggests(CommandSuggestions.forSource(source -> source.getPlayer() == null ? List.of()
                        : ignores.listOf(source.getPlayer().getUUID()).stream().map(IgnoreEntry::name).toList()))
                .executes(playerOnly.executes((context, owner) -> {
                    String name = StringArgumentType.getString(context, PLAYER_ARGUMENT);
                    Optional<IgnoreEntry> entry = ignores.find(owner.getUUID(), name);
                    if (entry.isEmpty()) {
                        view.notIgnored(context.getSource(), name);
                        return 0;
                    }
                    ignores.unignore(owner.getUUID(), entry.get());
                    view.removed(context.getSource(), entry.get().name());
                    return Command.SINGLE_SUCCESS;
                })));
    }
}
