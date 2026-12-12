package com.panita.enriquecraft.chat.message;

import com.panita.enriquecraft.chat.data.IgnoreEntry;
import com.panita.enriquecraft.chat.data.IgnoreScope;
import com.panita.enriquecraft.chat.data.IgnoreSource;
import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.message.Messenger;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Reports what happened to the list of players someone ignores. Presentation only: the rules are the service's. */
public final class IgnoreView {

    private final Messenger messenger;

    public IgnoreView(Messenger messenger) {
        this.messenger = messenger;
    }

    /** @param updated whether the player was already ignored and what is ignored of them changed */
    public void added(CommandSourceStack source, IgnoreEntry entry, boolean updated) {
        messenger.send(source, Message.success(updated ? ChatMessages.Ignore.UPDATED : ChatMessages.Ignore.ADDED).prefixed()
                .with("player", entry.name()).with("source", sourceText(entry.source())).with("scope", scopeText(entry.scope())));
    }

    public void unknown(CommandSourceStack source, String player) {
        messenger.send(source, Message.error(ChatMessages.Ignore.UNKNOWN).prefixed().with("player", player));
    }

    public void noDiscord(CommandSourceStack source, String player) {
        messenger.send(source, Message.error(ChatMessages.Ignore.NO_DISCORD).prefixed().with("player", player));
    }

    public void removed(CommandSourceStack source, String player) {
        messenger.send(source, Message.success(ChatMessages.Ignore.REMOVED).prefixed().with("player", player));
    }

    public void notIgnored(CommandSourceStack source, String player) {
        messenger.send(source, Message.warning(ChatMessages.Ignore.NOT_IGNORED).prefixed().with("player", player));
    }

    public void self(CommandSourceStack source) {
        messenger.send(source, Message.error(ChatMessages.Ignore.SELF).prefixed());
    }

    public void exempt(CommandSourceStack source, String player) {
        messenger.send(source, Message.error(ChatMessages.Ignore.EXEMPT).prefixed().with("player", player));
    }

    public void limit(CommandSourceStack source, int max) {
        messenger.send(source, Message.error(ChatMessages.Ignore.LIMIT).prefixed().with("max", max));
    }

    public void list(CommandSourceStack source, List<IgnoreEntry> entries) {
        if (entries.isEmpty()) {
            messenger.send(source, Message.info(ChatMessages.Ignore.LIST_EMPTY).prefixed());
            return;
        }
        messenger.send(source, Message.info(ChatMessages.Ignore.LIST_HEADER).prefixed().with("count", entries.size()));
        for (IgnoreEntry entry : entries) {
            messenger.send(source, Message.plain(ChatMessages.Ignore.LIST_ENTRY)
                    .with("player", entry.name()).with("source", sourceText(entry.source())).with("scope", scopeText(entry.scope())));
        }
    }

    private Component sourceText(IgnoreSource source) {
        String template = switch (source) {
            case GLOBAL -> ChatMessages.Ignore.SOURCE_GLOBAL;
            case DISCORD -> ChatMessages.Ignore.SOURCE_DISCORD;
            case MINECRAFT -> ChatMessages.Ignore.SOURCE_MINECRAFT;
        };
        return messenger.format(Message.plain(template));
    }

    /** Formatted as a template so the messages file can change the wording. */
    private Component scopeText(IgnoreScope scope) {
        String template = switch (scope) {
            case ALL -> ChatMessages.Ignore.SCOPE_ALL;
            case CHAT -> ChatMessages.Ignore.SCOPE_CHAT;
            case PRIVATE -> ChatMessages.Ignore.SCOPE_PRIVATE;
        };
        return messenger.format(Message.plain(template));
    }
}
