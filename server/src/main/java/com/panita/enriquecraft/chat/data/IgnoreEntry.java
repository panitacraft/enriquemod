package com.panita.enriquecraft.chat.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.UUID;

/**
 * One player a player ignores. The name is the real name at the time, only to show and to find the entry again; the player is told
 * apart by their id.
 *
 * @param chat    their lines in chat are not shown
 * @param privateMessages their private messages are not delivered
 */
public record IgnoreEntry(UUID target, String name, boolean chat, boolean privateMessages) {

    public static final Codec<IgnoreEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.STRING_CODEC.fieldOf("target").forGetter(IgnoreEntry::target),
            Codec.STRING.fieldOf("name").forGetter(IgnoreEntry::name),
            Codec.BOOL.fieldOf("chat").forGetter(IgnoreEntry::chat),
            Codec.BOOL.fieldOf("privateMessages").forGetter(IgnoreEntry::privateMessages)
    ).apply(instance, IgnoreEntry::new));

    public static IgnoreEntry of(UUID target, String name, IgnoreScope scope) {
        return new IgnoreEntry(target, name, scope.coversChat(), scope.coversPrivate());
    }

    public IgnoreScope scope() {
        if (chat && privateMessages) {
            return IgnoreScope.ALL;
        }
        return chat ? IgnoreScope.CHAT : IgnoreScope.PRIVATE;
    }
}
