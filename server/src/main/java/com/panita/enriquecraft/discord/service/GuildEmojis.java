package com.panita.enriquecraft.discord.service;

import com.panita.enriquecraft.chat.service.ExternalEmojis;
import com.panita.enriquecraft.core.art.InlineArts;
import com.panita.enriquecraft.core.network.ClientCapabilities;
import com.panita.enriquecraft.core.network.ClientFeature;
import com.panita.enriquecraft.discord.network.EmojiListS2C;
import com.panita.enriquecraft.discord.protocol.InFrame;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

/**
 * The custom emojis of the Discord server, as the bot lists them. They are given to chat, which draws {@code :name:} as the picture
 * for the players who may use emojis (a vanilla client reads the name), and to each client companion that announced the picker, which
 * lists them in the chat screen. Used on the server thread only.
 */
public final class GuildEmojis {

    private final ClientCapabilities capabilities;
    private final InlineArts arts;
    private final ExternalEmojis chatEmojis;
    private final BooleanSupplier enabled;
    private List<InFrame.Emoji> emojis = List.of();

    public GuildEmojis(ClientCapabilities capabilities, InlineArts arts, ExternalEmojis chatEmojis, BooleanSupplier enabled) {
        this.capabilities = capabilities;
        this.arts = arts;
        this.chatEmojis = chatEmojis;
        this.enabled = enabled;
    }

    /** The bot sent the list again; it replaces the one there was, for chat and for every picker. */
    public void update(MinecraftServer server, List<InFrame.Emoji> list) {
        if (!enabled.getAsBoolean()) {
            return;
        }
        emojis = List.copyOf(list);
        chatEmojis.set(pictures(emojis));
        server.getPlayerList().getPlayers().forEach(this::sendTo);
    }

    /** Gives the list to a player whose client has the picker; others have nothing to receive it with. */
    public void sendTo(ServerPlayer player) {
        if (enabled.getAsBoolean() && !emojis.isEmpty() && capabilities.supports(player.getUUID(), ClientFeature.EMOJI_PICKER)) {
            ServerPlayNetworking.send(player, new EmojiListS2C(emojis.stream()
                    .map(emoji -> new EmojiListS2C.Entry(emoji.name(), emoji.id(), emoji.animated())).toList()));
        }
    }

    /** Each {@code :name:} with its picture drawn in its place for a companion; the first emoji of a name wins. */
    private Map<String, Component> pictures(List<InFrame.Emoji> list) {
        Map<String, Component> pictures = new HashMap<>();
        for (InFrame.Emoji emoji : list) {
            String written = ":" + emoji.name() + ":";
            pictures.putIfAbsent(written, arts.wrapEmoji(Component.literal(written), DiscordDelivery.emojiUrl(emoji.id(), emoji.animated())));
        }
        return pictures;
    }
}
