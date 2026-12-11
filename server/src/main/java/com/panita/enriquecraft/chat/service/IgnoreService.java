package com.panita.enriquecraft.chat.service;

import com.panita.enriquecraft.chat.ChatPermissions;
import com.panita.enriquecraft.chat.data.IgnoreBook;
import com.panita.enriquecraft.chat.data.IgnoreEntry;
import com.panita.enriquecraft.core.framework.data.SnbtStore;
import com.panita.enriquecraft.core.framework.data.WorldData;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Who ignores whom. A player who ignores another no longer sees what that person says in chat, in the game or from Discord, and no
 * longer receives their private messages, as they chose. Nothing tells the ignored person: what they write looks the same to them.
 * Staff the permission manager exempts cannot be ignored, so a warning always arrives. Used from the server thread only.
 */
public final class IgnoreService {

    public enum Outcome { ADDED, UPDATED, LIMIT }

    /** What one player ignores, as lookups by the id in the game and by the Discord id, which a line asks for once for each reader. */
    private record Index(Map<UUID, IgnoreEntry> byTarget, Map<String, IgnoreEntry> byDiscordId, List<IgnoreEntry> entries) {
        static final Index NONE = new Index(Map.of(), Map.of(), List.of());
    }

    private final SnbtStore<List<IgnoreBook>> store;
    /** The books as lookups, rebuilt whenever the stored books are replaced. */
    private Map<UUID, Index> index = Map.of();
    private List<IgnoreBook> indexedFrom;

    public IgnoreService(WorldData worldData) {
        this.store = worldData.register("ignores.snbt", IgnoreBook.CODEC.listOf(), List.of());
    }

    /** Whether the reader must not see this speaker's line in chat. */
    public boolean hidesChat(ServerPlayer reader, ServerPlayer speaker) {
        return indexOf(reader.getUUID()).byTarget().get(speaker.getUUID()) instanceof IgnoreEntry entry
                && entry.minecraft() && entry.chat() && !ChatPermissions.isIgnoreExempt(speaker);
    }

    /** Whether the reader must not receive this sender's private message. */
    public boolean hidesPrivate(ServerPlayer reader, ServerPlayer sender) {
        return indexOf(reader.getUUID()).byTarget().get(sender.getUUID()) instanceof IgnoreEntry entry
                && entry.minecraft() && entry.privateMessages() && !ChatPermissions.isIgnoreExempt(sender);
    }

    /**
     * Whether the reader must not see a line a Discord member wrote.
     *
     * @param asPlayer the member as a player online, when they are one: staff who are exempt cannot be ignored
     */
    public boolean hidesExternal(ServerPlayer reader, String discordId, @Nullable ServerPlayer asPlayer) {
        return indexOf(reader.getUUID()).byDiscordId().get(discordId) instanceof IgnoreEntry entry
                && entry.discord() && entry.chat() && (asPlayer == null || !ChatPermissions.isIgnoreExempt(asPlayer));
    }

    /**
     * Ignores a person, or changes what is ignored of someone already ignored.
     *
     * @param max how many people one player may ignore
     */
    public Outcome ignore(UUID owner, IgnoreEntry entry, int max) {
        List<IgnoreEntry> entries = new ArrayList<>(indexOf(owner).entries());
        boolean already = entries.removeIf(entry::isSamePerson);
        if (!already && entries.size() >= max) {
            return Outcome.LIMIT;
        }
        entries.add(entry);
        save(owner, entries);
        return already ? Outcome.UPDATED : Outcome.ADDED;
    }

    /** @return whether the person was ignored */
    public boolean unignore(UUID owner, IgnoreEntry entry) {
        List<IgnoreEntry> entries = new ArrayList<>(indexOf(owner).entries());
        if (!entries.removeIf(entry::isSamePerson)) {
            return false;
        }
        save(owner, entries);
        return true;
    }

    /** The entry whose name is this one, ignoring case. */
    public Optional<IgnoreEntry> find(UUID owner, String name) {
        String wanted = name.toLowerCase(Locale.ROOT);
        return indexOf(owner).entries().stream().filter(entry -> entry.name().toLowerCase(Locale.ROOT).equals(wanted)).findFirst();
    }

    /** Everyone the player ignores, by name. */
    public List<IgnoreEntry> listOf(UUID owner) {
        return indexOf(owner).entries().stream().sorted(Comparator.comparing(entry -> entry.name().toLowerCase(Locale.ROOT))).toList();
    }

    private void save(UUID owner, List<IgnoreEntry> entries) {
        List<IgnoreBook> books = new ArrayList<>(store.get());
        books.removeIf(book -> book.owner().equals(owner));
        if (!entries.isEmpty()) {
            books.add(new IgnoreBook(owner, List.copyOf(entries)));
        }
        store.set(List.copyOf(books));
    }

    private Index indexOf(UUID owner) {
        List<IgnoreBook> books = store.get();
        if (books != indexedFrom) {
            Map<UUID, Index> built = new HashMap<>();
            for (IgnoreBook book : books) {
                Map<UUID, IgnoreEntry> byTarget = new HashMap<>();
                Map<String, IgnoreEntry> byDiscordId = new HashMap<>();
                for (IgnoreEntry entry : book.entries()) {
                    entry.target().ifPresent(target -> byTarget.put(target, entry));
                    entry.discordId().ifPresent(id -> byDiscordId.put(id, entry));
                }
                built.put(book.owner(), new Index(byTarget, byDiscordId, book.entries()));
            }
            index = built;
            indexedFrom = books;
        }
        return index.getOrDefault(owner, Index.NONE);
    }
}
