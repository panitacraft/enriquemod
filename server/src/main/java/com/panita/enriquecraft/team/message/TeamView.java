package com.panita.enriquecraft.team.message;

import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.message.Messenger;
import com.panita.enriquecraft.staff.data.Dimensions;
import com.panita.enriquecraft.team.data.Team;
import com.panita.enriquecraft.team.data.TeamMember;
import com.panita.enriquecraft.team.service.TeamService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.stream.Collectors;

/**
 * What the commands that manage teams tell staff. Presentation only.
 */
public final class TeamView {

    /** The values a command can refuse. */
    public enum Invalid {
        ID,
        NAME,
        TEXT,
        COLOR
    }

    private final Messenger messenger;

    public TeamView(Messenger messenger) {
        this.messenger = messenger;
    }

    public void created(CommandSourceStack source, Team team, String emblemId) {
        send(source, Message.success(TeamMessages.Result.CREATED).with("name", Component.literal(team.displayName()))
                .with("emblem", Component.literal(emblemId)));
    }

    public void deleted(CommandSourceStack source, String id) {
        send(source, Message.success(TeamMessages.Result.DELETED).with("id", Component.literal(id)));
    }

    public void added(CommandSourceStack source, Team team, String player) {
        send(source, Message.success(TeamMessages.Result.ADDED).with("player", Component.literal(player)).with("name", name(team)));
    }

    public void removed(CommandSourceStack source, Team team, String player) {
        send(source, Message.success(TeamMessages.Result.REMOVED).with("player", Component.literal(player)).with("name", name(team)));
    }

    public void renamed(CommandSourceStack source, Team team) {
        send(source, Message.success(TeamMessages.Result.NAME_SET).with("id", Component.literal(team.id())).with("name", name(team)));
    }

    public void described(CommandSourceStack source, Team team) {
        send(source, Message.success(TeamMessages.Result.TEXT_SET).with("name", name(team)));
    }

    public void colored(CommandSourceStack source, Team team) {
        send(source, Message.success(TeamMessages.Result.COLOR_SET).with("name", name(team)).with("color", color(team)));
    }

    public void prankSet(CommandSourceStack source, Team team, String levelTitle) {
        send(source, Message.success(TeamMessages.Result.PRANK_SET).with("name", name(team)).with("level", Component.literal(levelTitle)));
    }

    public void baseSet(CommandSourceStack source, Team team, TeamService.BaseDimension dimension, BlockPos position) {
        send(source, Message.success(TeamMessages.Result.BASE_SET).with("name", name(team))
                .with("dimension", dimensionName(dimension)).with("position", position(position)));
    }

    public void baseCleared(CommandSourceStack source, Team team, TeamService.BaseDimension dimension) {
        send(source, Message.success(TeamMessages.Result.BASE_CLEARED).with("name", name(team)).with("dimension", dimensionName(dimension)));
    }

    public void wrongDimension(CommandSourceStack source, TeamService.BaseDimension dimension) {
        send(source, Message.error(TeamMessages.Result.BASE_WRONG_DIMENSION).with("dimension", dimensionName(dimension)));
    }

    public void badDimension(CommandSourceStack source) {
        send(source, Message.error(TeamMessages.Result.BAD_DIMENSION));
    }

    public void noTeam(CommandSourceStack source, String id) {
        send(source, Message.error(TeamMessages.Result.NO_TEAM).with("id", Component.literal(id)));
    }

    public void exists(CommandSourceStack source, String id) {
        send(source, Message.error(TeamMessages.Result.EXISTS).with("id", Component.literal(id)));
    }

    public void invalid(CommandSourceStack source, Invalid what) {
        String template = switch (what) {
            case ID -> TeamMessages.Result.BAD_ID;
            case NAME -> TeamMessages.Result.BAD_NAME;
            case TEXT -> TeamMessages.Result.BAD_TEXT;
            case COLOR -> TeamMessages.Result.BAD_COLOR;
        };
        send(source, Message.error(template));
    }

    public void badPrank(CommandSourceStack source, String level) {
        send(source, Message.error(TeamMessages.Result.BAD_PRANK).with("level", Component.literal(level)));
    }

    public void unknownPlayer(CommandSourceStack source, String player) {
        send(source, Message.error(TeamMessages.Result.UNKNOWN_PLAYER).with("player", Component.literal(player)));
    }

    public void alreadyMember(CommandSourceStack source, String player, Team team) {
        send(source, Message.error(TeamMessages.Result.ALREADY_MEMBER).with("player", Component.literal(player)).with("name", name(team)));
    }

    public void inOtherTeam(CommandSourceStack source, String player, Team team) {
        send(source, Message.error(TeamMessages.Result.IN_OTHER_TEAM).with("player", Component.literal(player)).with("name", name(team)));
    }

    public void notMember(CommandSourceStack source, String player, Team team) {
        send(source, Message.error(TeamMessages.Result.NOT_MEMBER).with("player", Component.literal(player)).with("name", name(team)));
    }

    /** All the data of one team, one line each. */
    public void info(CommandSourceStack source, Team team, String emblemId, String prankTitle) {
        send(source, Message.plain(TeamMessages.Info.HEADER).with("name", Component.literal(team.displayName())).with("id", Component.literal(team.id())));
        send(source, Message.plain(TeamMessages.Info.TEXT).with("text", team.description().isEmpty() ? none() : Component.literal(team.description())));
        send(source, Message.plain(TeamMessages.Info.COLOR).with("color", color(team)));
        send(source, Message.plain(TeamMessages.Info.PRANK).with("level", Component.literal(prankTitle)));
        send(source, Message.plain(TeamMessages.Info.BASE).with("dimension", dimensionName(TeamService.BaseDimension.OVERWORLD))
                .with("position", team.overworldBase().map(TeamView::position).orElseGet(this::none)));
        send(source, Message.plain(TeamMessages.Info.BASE).with("dimension", dimensionName(TeamService.BaseDimension.NETHER))
                .with("position", team.netherBase().map(TeamView::position).orElseGet(this::none)));
        send(source, Message.plain(TeamMessages.Info.EMBLEM).with("emblem", Component.literal(emblemId)));
        send(source, Message.plain(TeamMessages.Info.MEMBERS).with("count", team.members().size())
                .with("members", team.members().isEmpty() ? none() : Component.literal(
                        team.members().stream().map(TeamMember::name).collect(Collectors.joining(", ")))));
    }

    public void list(CommandSourceStack source, List<Team> teams) {
        if (teams.isEmpty()) {
            send(source, Message.info(TeamMessages.Info.LIST_EMPTY));
            return;
        }
        send(source, Message.plain(TeamMessages.Info.LIST_HEADER).with("count", teams.size()));
        for (Team team : teams) {
            send(source, Message.plain(TeamMessages.Info.LIST_ENTRY).with("name", name(team)).with("id", Component.literal(team.id()))
                    .with("count", team.members().size()));
        }
    }

    private void send(CommandSourceStack source, Message message) {
        messenger.send(source, message.hasPrefix() ? message : message.prefixed());
    }

    private Component none() {
        return messenger.format(Message.plain(TeamMessages.Info.NONE));
    }

    /** The name of the team in its own color. */
    private static Component name(Team team) {
        return Component.literal(team.displayName()).withColor(rgb(team));
    }

    private static Component color(Team team) {
        return Component.literal(team.color()).withColor(rgb(team));
    }

    private static int rgb(Team team) {
        return TextColor.parseColor(team.color()).result().map(TextColor::getValue).orElse(0xFFFFFF);
    }

    private static Component position(BlockPos position) {
        return Component.literal(position.getX() + " " + position.getY() + " " + position.getZ());
    }

    private static Component dimensionName(TeamService.BaseDimension dimension) {
        return Dimensions.coloredName(dimension == TeamService.BaseDimension.OVERWORLD ? Level.OVERWORLD : Level.NETHER);
    }
}
