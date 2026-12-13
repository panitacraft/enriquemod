package com.panita.enriquecraft.profile.commands.profile;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.core.message.PlayerOnly;
import com.panita.enriquecraft.chat.service.KnownPlayers;
import com.panita.enriquecraft.compat.ServerCompat;
import com.panita.enriquecraft.profile.ProfilePermissions;
import com.panita.enriquecraft.profile.commands.ProfileCommand;
import com.panita.enriquecraft.profile.message.ProfileMessages;
import com.panita.enriquecraft.profile.message.ProfileView;
import com.panita.enriquecraft.profile.service.ProfileRefresher;
import com.panita.enriquecraft.profile.service.ProfileSubjects;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import com.panita.enriquecraft.core.framework.command.CommandSuggestions;

/**
 * {@code /profile refresh}: the player reads their own emblems again from Panitacraft, after a wait that keeps the command from
 * being used to flood the API. {@code /profile refresh all} is for administrators, and staff can name another player, online or not,
 * to read that player again.
 */
@CommandSpec(name = "refresh", parent = ProfileCommand.class, description = ProfileMessages.Commands.REFRESH_DESCRIPTION)
public final class RefreshSubcommand implements ModCommand {

    private static final String PLAYER_ARGUMENT = "player";

    private final ProfileRefresher refresher;
    private final ProfileView view;
    private final PlayerOnly playerOnly;
    private final ProfileSubjects subjects;
    private final KnownPlayers known;

    public RefreshSubcommand(ProfileRefresher refresher, ProfileView view, PlayerOnly playerOnly, ProfileSubjects subjects, KnownPlayers known) {
        this.refresher = refresher;
        this.view = view;
        this.playerOnly = playerOnly;
        this.subjects = subjects;
        this.known = known;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.executes(playerOnly.executes((context, player) -> {
            refresher.refreshSelf(player).thenAccept(result -> view.selfRefresh(player, result));
            return Command.SINGLE_SUCCESS;
        })).then(Commands.argument(PLAYER_ARGUMENT, ServerCompat.get().wordArgument())
                .requires(ProfilePermissions.refreshOthers())
                .suggests(CommandSuggestions.forServer(known::namesOn))
                .executes(context -> {
                    CommandSourceStack source = context.getSource();
                    String name = StringArgumentType.getString(context, PLAYER_ARGUMENT);
                    subjects.find(source.getServer(), name).ifPresentOrElse(
                            user -> refresher.refreshOther(source.getServer(), user.id(), user.name())
                                    .thenAccept(outcome -> view.otherRefreshed(source, user.name(), outcome)),
                            () -> view.unknownPlayer(source, name));
                    return Command.SINGLE_SUCCESS;
                }));
    }
}
