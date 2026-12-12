package com.panita.enriquecraft.team.message;

import com.panita.enriquecraft.chat.message.SenderNameView;
import com.panita.enriquecraft.chat.service.ChatHeads;
import com.panita.enriquecraft.core.art.InlineArts;
import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.message.Messenger;
import com.panita.enriquecraft.profile.service.EmblemPlaceholders;
import com.panita.enriquecraft.profile.service.ProfileService;
import com.panita.enriquecraft.team.data.Team;
import com.panita.enriquecraft.team.service.TeamEmblems;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.Optional;

/**
 * Builds and sends the lines of a team's chat. Presentation only: who gets a line is decided by {@code TeamChat}.
 * <p>
 * A line is the head of the sender, the emblem of the team and its prank level, the name of the sender in the color of the team, the
 * emblems the sender chose, and what they wrote in the color of the team. The emblem of the team is always there, whether or not the
 * sender chose to show it next to their name.
 */
public final class TeamChatView {

    private final Messenger messenger;
    private final ChatHeads heads;
    private final SenderNameView names;
    private final EmblemPlaceholders emblems;
    private final ProfileService profiles;
    private final TeamEmblems teamEmblems;
    private final InlineArts arts;

    public TeamChatView(Messenger messenger, ChatHeads heads, SenderNameView names, EmblemPlaceholders emblems, ProfileService profiles,
                        TeamEmblems teamEmblems, InlineArts arts) {
        this.messenger = messenger;
        this.heads = heads;
        this.names = names;
        this.emblems = emblems;
        this.profiles = profiles;
        this.teamEmblems = teamEmblems;
        this.arts = arts;
    }

    /** The line the text of the sender makes in the chat of their team. */
    public Component line(ServerPlayer sender, Team team, Component text) {
        int color = TextColor.parseColor(team.color()).result().map(TextColor::getValue).orElse(0xFFFFFF);
        Component emblem = emblems.system(profiles.emblemFor(sender, teamEmblems.idOf(team), team.displayName(),
                Optional.of(team.description()).filter(description -> !description.isBlank())));
        Component line = messenger.format(Message.plain(TeamMessages.Chat.FORMAT)
                .with("emblem", emblem)
                .with("prank", emblems.system(profiles.prankLevel(team.prank())))
                .with("sender", names.of(sender).copy().withColor(color))
                .with("emblems", emblems.lore(profiles.emblemsOf(sender)))
                .with("message", Component.empty().withColor(color).append(text)), sender);
        return heads.of(sender).<Component>map(head -> Component.empty().append(head).append(line)).orElse(line);
    }

    /** Delivers the line to the team and to the console, after telling the readers who draw art what its images are. */
    public void deliver(MinecraftServer server, Collection<ServerPlayer> readers, Component line) {
        arts.announce(readers, line);
        messenger.deliver(server, readers, line);
    }

    public void notInTeam(ServerPlayer player) {
        messenger.send(player, Message.error(TeamMessages.Chat.NOT_IN_TEAM).prefixed());
    }
}
