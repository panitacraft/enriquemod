package com.panita.enriquecraft.chat.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * One person a player ignores. The name is the real Minecraft name at the time, to show and to find the entry again. The person is
 * told apart by their id in the game, by their Discord id, or by both when they have linked an account; one of them is always known.
 * A player who is away has no id in the game that the server could read, so ignoring someone from Discord needs no more than their
 * Discord id.
 *
 * @param target          their id in the game, when it is known
 * @param discordId       their Discord id, when they have a linked account
 * @param minecraft       what they say in the game is ignored
 * @param discord         what they say in Discord is ignored
 * @param chat            their lines in chat are not shown
 * @param privateMessages their private messages are not delivered; only the game has them
 */
public record IgnoreEntry(Optional<UUID> target, String name, Optional<String> discordId, boolean minecraft, boolean discord, boolean chat,
                          boolean privateMessages) {

    public static final Codec<IgnoreEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.STRING_CODEC.optionalFieldOf("target").forGetter(IgnoreEntry::target),
            Codec.STRING.fieldOf("name").forGetter(IgnoreEntry::name),
            Codec.STRING.optionalFieldOf("discordId").forGetter(IgnoreEntry::discordId),
            // An entry of an earlier version is one of the game only
            Codec.BOOL.optionalFieldOf("minecraft", true).forGetter(IgnoreEntry::minecraft),
            Codec.BOOL.optionalFieldOf("discord", false).forGetter(IgnoreEntry::discord),
            Codec.BOOL.fieldOf("chat").forGetter(IgnoreEntry::chat),
            Codec.BOOL.fieldOf("privateMessages").forGetter(IgnoreEntry::privateMessages)
    ).apply(instance, IgnoreEntry::new));

    /** Discord has no private messages, so what is ignored there is only chat, whatever the scope says. */
    public static IgnoreEntry of(Optional<UUID> target, String name, Optional<String> discordId, IgnoreSource source, IgnoreScope scope) {
        boolean onlyDiscord = source == IgnoreSource.DISCORD;
        return new IgnoreEntry(target, name, discordId, source.coversMinecraft(), source.coversDiscord(),
                onlyDiscord || scope.coversChat(), !onlyDiscord && scope.coversPrivate());
    }

    public IgnoreScope scope() {
        if (chat && privateMessages) {
            return IgnoreScope.ALL;
        }
        return chat ? IgnoreScope.CHAT : IgnoreScope.PRIVATE;
    }

    public IgnoreSource source() {
        if (minecraft && discord) {
            return IgnoreSource.GLOBAL;
        }
        return discord ? IgnoreSource.DISCORD : IgnoreSource.MINECRAFT;
    }

    /** Whether the other entry is about the same person: the same id in the game, the same Discord id, or the same name. */
    public boolean isSamePerson(IgnoreEntry other) {
        return (target.isPresent() && target.equals(other.target))
                || (discordId.isPresent() && discordId.equals(other.discordId))
                || name.toLowerCase(Locale.ROOT).equals(other.name.toLowerCase(Locale.ROOT));
    }
}
