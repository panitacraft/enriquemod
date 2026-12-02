package com.panita.enriquecraft.chat.commands.ignore;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.panita.enriquecraft.chat.ChatPermissions;
import com.panita.enriquecraft.chat.config.ChatConfig;
import com.panita.enriquecraft.chat.data.IgnoreScope;
import com.panita.enriquecraft.chat.message.ChatMessages;
import com.panita.enriquecraft.chat.message.IgnoreView;
import com.panita.enriquecraft.chat.service.IgnoreService;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.core.message.PlayerOnly;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;

import java.util.Locale;

/**
 * {@code /ignore add <player> [all|chat|private]}: stops showing what a player says in chat, delivering their private messages, or
 * both (the default). Run again for the same player it changes what is ignored. The player is picked as any command picks one, so a
 * nickname stands for them, and they must be online.
 */
@CommandSpec(name = "add", parent = IgnoreCommand.class, description = ChatMessages.Ignore.ADD_DESCRIPTION)
public final class IgnoreAddSubcommand implements ModCommand {

    private static final String PLAYER_ARGUMENT = "player";

    private final PlayerOnly playerOnly;
    private final IgnoreService ignores;
    private final IgnoreView view;
    private final ChatConfig config;

    public IgnoreAddSubcommand(PlayerOnly playerOnly, IgnoreService ignores, IgnoreView view, ChatConfig config) {
        this.playerOnly = playerOnly;
        this.ignores = ignores;
        this.view = view;
        this.config = config;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        var player = Commands.argument(PLAYER_ARGUMENT, EntityArgument.player())
                .executes(playerOnly.executes((context, owner) -> add(context, owner, IgnoreScope.ALL)));
        for (IgnoreScope scope : IgnoreScope.values()) {
            player.then(Commands.literal(scope.name().toLowerCase(Locale.ROOT))
                    .executes(playerOnly.executes((context, owner) -> add(context, owner, scope))));
        }
        builder.then(player);
    }

    private int add(CommandContext<CommandSourceStack> context, ServerPlayer owner, IgnoreScope scope) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer target = EntityArgument.getPlayer(context, PLAYER_ARGUMENT);
        String name = target.getGameProfile().name();
        if (target.getUUID().equals(owner.getUUID())) {
            view.self(source);
            return 0;
        }
        if (ChatPermissions.isIgnoreExempt(target)) {
            view.exempt(source, name);
            return 0;
        }
        IgnoreService.Outcome outcome = ignores.ignore(owner.getUUID(), target.getUUID(), name, scope, config.ignoreMaxPerPlayer.get());
        if (outcome == IgnoreService.Outcome.LIMIT) {
            view.limit(source, config.ignoreMaxPerPlayer.get());
            return 0;
        }
        view.added(source, name, scope, outcome == IgnoreService.Outcome.UPDATED);
        return Command.SINGLE_SUCCESS;
    }
}
