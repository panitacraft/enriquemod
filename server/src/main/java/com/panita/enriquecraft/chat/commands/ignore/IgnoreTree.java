package com.panita.enriquecraft.chat.commands.ignore;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.panita.enriquecraft.chat.data.IgnoreScope;
import com.panita.enriquecraft.chat.data.IgnoreSource;
import com.panita.enriquecraft.chat.message.IgnoreView;
import com.panita.enriquecraft.chat.service.IgnoreActions;
import com.panita.enriquecraft.chat.service.KnownPlayers;
import com.panita.enriquecraft.compat.ServerCompat;
import com.panita.enriquecraft.core.message.PlayerOnly;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import com.panita.enriquecraft.core.framework.command.CommandSuggestions;
import net.minecraft.server.level.ServerPlayer;

import java.util.Locale;

/**
 * The arguments of the command that ignores somebody, {@code [global|discord|minecraft] <player> [all|chat|private]}, which {@code
 * /ignore} and {@code /ignore add} both take. Without a source the player is ignored everywhere. The player is a name: of someone
 * online or on the whitelist, or their nickname, so someone who is away can be ignored too. Discord has no private messages, so the
 * scope {@code private} is not offered for it.
 */
final class IgnoreTree {

    private static final String PLAYER_ARGUMENT = "player";

    private final PlayerOnly playerOnly;
    private final IgnoreActions actions;
    private final IgnoreView view;
    private final KnownPlayers known;

    IgnoreTree(PlayerOnly playerOnly, IgnoreActions actions, IgnoreView view, KnownPlayers known) {
        this.playerOnly = playerOnly;
        this.actions = actions;
        this.view = view;
        this.known = known;
    }

    void attach(LiteralArgumentBuilder<CommandSourceStack> builder) {
        for (IgnoreSource source : IgnoreSource.values()) {
            builder.then(Commands.literal(source.keyword()).then(player(source)));
        }
        builder.then(player(IgnoreSource.GLOBAL));
    }

    private RequiredArgumentBuilder<CommandSourceStack, String> player(IgnoreSource source) {
        RequiredArgumentBuilder<CommandSourceStack, String> player = Commands.argument(PLAYER_ARGUMENT, ServerCompat.get().wordArgument())
                .suggests(CommandSuggestions.forServer(known::namesOn))
                .executes(playerOnly.executes((context, owner) -> add(context, owner, source, IgnoreScope.ALL)));
        for (IgnoreScope scope : IgnoreScope.values()) {
            if (source == IgnoreSource.DISCORD && scope == IgnoreScope.PRIVATE) {
                continue;
            }
            player.then(Commands.literal(scope.name().toLowerCase(Locale.ROOT))
                    .executes(playerOnly.executes((context, owner) -> add(context, owner, source, scope))));
        }
        return player;
    }

    private int add(CommandContext<CommandSourceStack> context, ServerPlayer owner, IgnoreSource source, IgnoreScope scope) {
        CommandSourceStack commandSource = context.getSource();
        String typed = StringArgumentType.getString(context, PLAYER_ARGUMENT);
        return switch (actions.add(commandSource.getServer(), owner, typed, source, scope)) {
            case IgnoreActions.Result.Added added -> {
                view.added(commandSource, added.entry(), added.updated());
                yield Command.SINGLE_SUCCESS;
            }
            case IgnoreActions.Result.Unknown unknown -> reject(() -> view.unknown(commandSource, typed));
            case IgnoreActions.Result.Self self -> reject(() -> view.self(commandSource));
            case IgnoreActions.Result.Exempt exempt -> reject(() -> view.exempt(commandSource, exempt.name()));
            case IgnoreActions.Result.NoDiscord noDiscord -> reject(() -> view.noDiscord(commandSource, noDiscord.name()));
            case IgnoreActions.Result.Limit limit -> reject(() -> view.limit(commandSource, limit.max()));
        };
    }

    private static int reject(Runnable report) {
        report.run();
        return 0;
    }
}
