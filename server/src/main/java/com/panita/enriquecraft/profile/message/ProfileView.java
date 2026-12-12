package com.panita.enriquecraft.profile.message;

import com.panita.enriquecraft.core.event.CoreEvents;
import com.panita.enriquecraft.core.message.Durations;
import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.message.Messenger;
import com.panita.enriquecraft.profile.service.EmblemView;
import com.panita.enriquecraft.profile.service.PlayerEmblems;
import com.panita.enriquecraft.profile.service.ProfileLoader;
import com.panita.enriquecraft.profile.data.ProfileDetails;
import com.panita.enriquecraft.profile.service.ProfileDetailsService;
import com.panita.enriquecraft.profile.service.ProfileRefresher;
import com.panita.enriquecraft.profile.service.ProfileService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Optional;

/**
 * Tells players and staff how a refresh of profiles went. Presentation only: what a refresh does is decided by
 * {@link ProfileRefresher}.
 */
public final class ProfileView {

    private final Messenger messenger;

    public ProfileView(Messenger messenger) {
        this.messenger = messenger;
    }

    /** How a player's own refresh went. */
    public void selfRefresh(ServerPlayer player, ProfileRefresher.SelfResult result) {
        switch (result) {
            case ProfileRefresher.SelfResult.Cooling cooling ->
                    messenger.send(player, Message.warning(ProfileMessages.Refresh.COOLDOWN).prefixed().with("seconds", (int) cooling.seconds()));
            case ProfileRefresher.SelfResult.Finished finished -> messenger.send(player, switch (finished.outcome()) {
                case ProfileLoader.Outcome.Updated updated -> Message.success(ProfileMessages.Refresh.UPDATED).prefixed();
                // A forced read never ends as current; it is listed because the outcome type is shared with reads that may.
                case ProfileLoader.Outcome.Current current -> Message.success(ProfileMessages.Refresh.UPDATED).prefixed();
                case ProfileLoader.Outcome.NotLinked notLinked -> Message.warning(ProfileMessages.Refresh.NOT_LINKED).prefixed();
                case ProfileLoader.Outcome.Failed failed -> Message.error(ProfileMessages.Refresh.FAILED).prefixed();
                case ProfileLoader.Outcome.Busy busy -> Message.info(ProfileMessages.Refresh.BUSY).prefixed();
            });
        }
    }

    /**
     * Tells everyone that a player changed their prank level, in the game and, through {@link CoreEvents#BROADCAST}, in Discord. The
     * game's line carries the mod prefix; the one for Discord is the same words without it.
     */
    public void prankChanged(ServerPlayer player, String level) {
        MinecraftServer server = player.level().getServer();
        Message announcement = announcement(player.getDisplayName(), level);
        messenger.deliver(server, server.getPlayerList().getPlayers(), messenger.format(announcement.prefixed()));
        CoreEvents.BROADCAST.invoker().onBroadcast(plainAnnouncement(player.getDisplayName(), level));
    }

    /**
     * What asking to change the prank level came to, for the menu and for {@code /prank set}.
     *
     * @param level the title of the level asked for, or what was typed when it is not one
     */
    public void prankResult(ServerPlayer player, String level, ProfileService.PrankChange change) {
        switch (change.status()) {
            case CHANGED -> prankChanged(player, level);
            case COOLDOWN -> messenger.send(player, Message.warning(ProfileMessages.Prank.COOLDOWN).prefixed()
                    .with("time", Durations.format(change.remaining())));
            case NOT_LINKED -> messenger.send(player, Message.warning(ProfileMessages.Prank.NOT_LINKED).prefixed());
            case SAME -> messenger.send(player, Message.info(ProfileMessages.Prank.SAME).prefixed().with("level", level));
            case LOCKED -> messenger.send(player, Message.warning(ProfileMessages.Prank.LOCKED).prefixed());
            case RESTRICTED -> messenger.send(player, Message.warning(ProfileMessages.Prank.RESTRICTED).prefixed());
            case UNKNOWN -> messenger.send(player, Message.error(ProfileMessages.Prank.UNKNOWN).prefixed().with("level", level));
        }
    }

    /** The level a player is at and the ones they may choose, each a click away from the command that chooses it. */
    public void prankList(ServerPlayer player, PlayerEmblems emblems, List<EmblemView> choosable) {
        messenger.send(player, Message.info(ProfileMessages.Prank.LIST_CURRENT).prefixed().with("level", emblems.prank().title()));
        List<ServerPlayer> reader = List.of(player);
        messenger.deliver(reader, messenger.format(Message.plain(ProfileMessages.Prank.LIST_HEADER)));
        HoverEvent hover = new HoverEvent.ShowText(messenger.format(Message.plain(ProfileMessages.Prank.LIST_HOVER)));
        choosable.forEach(level -> messenger.deliver(reader,
                messenger.format(Message.plain(ProfileMessages.Prank.LIST_ENTRY).with("title", level.title()).with("id", level.id())).copy()
                        .withStyle(style -> style.withClickEvent(new ClickEvent.SuggestCommand("/prank set " + level.id())).withHoverEvent(hover))));
    }

    public void notAllowed(ServerPlayer player) {
        messenger.send(player, Message.error(ProfileMessages.Menu.NOT_ALLOWED).prefixed());
    }

    /** What saving a detail of the profile came to: the given message when it was saved, the reason when it was not. */
    public void saved(ServerPlayer player, ProfileDetailsService.Outcome outcome, Message success) {
        messenger.send(player, switch (outcome) {
            case SAVED -> success.prefixed();
            case TOO_LONG -> Message.warning(ProfileMessages.Edit.BIO_TOO_LONG).prefixed().with("max", ProfileDetails.BIO_MAX);
            case PRONOUNS_TOO_LONG -> Message.warning(ProfileMessages.Edit.PRONOUNS_TOO_LONG).prefixed().with("max", ProfileDetails.PRONOUNS_MAX);
            case NOT_LINKED -> Message.warning(ProfileMessages.Edit.NOT_LINKED).prefixed();
        });
    }

    /** The player's choice about the locator bar, once it is saved. */
    public static Message pingSoundsChanged(boolean wanted) {
        return Message.success(wanted ? ProfileMessages.Edit.PING_SOUNDS_ON : ProfileMessages.Edit.PING_SOUNDS_OFF);
    }

    public static Message locatorChanged(boolean shared) {
        return Message.success(shared ? ProfileMessages.Edit.LOCATOR_ON : ProfileMessages.Edit.LOCATOR_OFF);
    }

    /** The player marked a base. */
    public static Message baseMarked(Component position) {
        return Message.success(ProfileMessages.Edit.BASE_SAVED).with("position", position);
    }

    private static Message announcement(Component player, String level) {
        return Message.plain(ProfileMessages.Prank.CHANGED).with("player", player).with("level", level);
    }

    /** What Discord is told: the announcement as plain words, with no prefix and no colors. */
    String plainAnnouncement(Component player, String level) {
        return messenger.format(announcement(player, level)).getString();
    }

    /** How the refresh of one player by staff went. */
    public void otherRefreshed(CommandSourceStack source, String name, ProfileLoader.Outcome outcome) {
        messenger.send(source, switch (outcome) {
            case ProfileLoader.Outcome.Updated updated -> Message.success(ProfileMessages.Refresh.OTHER_UPDATED).prefixed().with("name", name);
            // A forced read never ends as current; it is listed because the outcome type is shared with reads that may.
            case ProfileLoader.Outcome.Current current -> Message.success(ProfileMessages.Refresh.OTHER_UPDATED).prefixed().with("name", name);
            case ProfileLoader.Outcome.NotLinked notLinked -> Message.warning(ProfileMessages.Refresh.OTHER_NOT_LINKED).prefixed().with("name", name);
            case ProfileLoader.Outcome.Failed failed -> Message.error(ProfileMessages.Refresh.FAILED).prefixed();
            case ProfileLoader.Outcome.Busy busy -> Message.info(ProfileMessages.Refresh.OTHER_BUSY).prefixed().with("name", name);
        });
    }

    /** The name given is nobody on the server. */
    public void unknownPlayer(CommandSourceStack source, String name) {
        messenger.send(source, Message.error(ProfileMessages.Menu.NOT_FOUND).prefixed().with("name", name));
    }

    /** How the refresh of everyone went; empty when one was already running. */
    public void allRefreshed(CommandSourceStack source, Optional<ProfileRefresher.Report> outcome) {
        outcome.ifPresentOrElse(
                report -> messenger.send(source, Message.success(ProfileMessages.Refresh.ALL_DONE).prefixed()
                        .with("updated", report.updated()).with("notLinked", report.notLinked()).with("failed", report.failed())),
                () -> messenger.send(source, Message.warning(ProfileMessages.Refresh.ALL_BUSY).prefixed()));
    }
}
