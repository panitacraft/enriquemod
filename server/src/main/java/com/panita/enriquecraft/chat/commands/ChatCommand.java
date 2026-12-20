package com.panita.enriquecraft.chat.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.panita.enriquecraft.chat.channel.ChannelDefinition;
import com.panita.enriquecraft.chat.channel.ChannelRegistry;
import com.panita.enriquecraft.chat.channel.ChannelSelection;
import com.panita.enriquecraft.chat.channel.RoutedChannel;
import com.panita.enriquecraft.chat.channel.RoutedChannels;
import com.panita.enriquecraft.chat.message.ChatMessages;
import com.panita.enriquecraft.chat.message.ChatView;
import com.panita.enriquecraft.compat.ServerCompat;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.CommandSuggestions;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.core.message.PlayerOnly;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.stream.Stream;

/**
 * {@code /chat [channel]}: says which channel the player writes in, or changes it. Picking a channel that another module added, such
 * as the team chat, switches to it, and picking it again goes back to the default channel.
 */
@CommandSpec(name = "chat", description = ChatMessages.Channel.CHAT_DESCRIPTION)
public final class ChatCommand implements ModCommand {

    private static final String CHANNEL_ARGUMENT = "channel";

    private final PlayerOnly playerOnly;
    private final ChannelRegistry channels;
    private final RoutedChannels routedChannels;
    private final ChannelSelection selection;
    private final ChatView view;

    public ChatCommand(PlayerOnly playerOnly, ChannelRegistry channels, RoutedChannels routedChannels, ChannelSelection selection, ChatView view) {
        this.playerOnly = playerOnly;
        this.channels = channels;
        this.routedChannels = routedChannels;
        this.selection = selection;
        this.view = view;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.executes(playerOnly.executes(this::show))
                .then(Commands.argument(CHANNEL_ARGUMENT, ServerCompat.get().wordArgument())
                        .suggests(CommandSuggestions.forSource(this::namesFor))
                        .executes(playerOnly.executes(this::change)));
    }

    private int show(CommandContext<CommandSourceStack> context, ServerPlayer player) {
        view.current(player, selection.currentId(player));
        return Command.SINGLE_SUCCESS;
    }

    private int change(CommandContext<CommandSourceStack> context, ServerPlayer player) {
        String name = StringArgumentType.getString(context, CHANNEL_ARGUMENT);
        RoutedChannel routed = routedChannels.find(name).orElse(null);
        if (routed != null) {
            return changeToRouted(player, routed);
        }
        ChannelDefinition channel = channels.find(name).orElse(null);
        if (channel == null) {
            view.unknownChannel(context.getSource(), name);
            return 0;
        }
        if (!channel.canUse(player)) {
            view.channelDenied(player, channel);
            return 0;
        }
        selection.select(player, channel);
        view.switched(player, channel.id());
        return Command.SINGLE_SUCCESS;
    }

    /** A routed channel is switched on and off: picking the one the player is in goes back to the default channel. */
    private int changeToRouted(ServerPlayer player, RoutedChannel routed) {
        if (!routed.canUse(player)) {
            view.channelDenied(player, routed.id());
            return 0;
        }
        if (selection.routed(player).filter(current -> current == routed).isPresent()) {
            selection.reset(player);
            view.switched(player, channels.defaultChannel().id());
        } else {
            selection.select(player, routed);
            view.switched(player, routed.id());
        }
        return Command.SINGLE_SUCCESS;
    }

    /** The ids of the channels the one who is typing may use; aliases still work when typed, but only the ids are suggested. */
    private Collection<String> namesFor(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        Stream<String> configured = channels.all().stream()
                .filter(channel -> player == null || channel.canUse(player))
                .map(ChannelDefinition::id);
        Stream<String> routed = routedChannels.all().stream()
                .filter(channel -> player == null || channel.canUse(player))
                .map(RoutedChannel::id);
        return Stream.concat(configured, routed).toList();
    }
}
