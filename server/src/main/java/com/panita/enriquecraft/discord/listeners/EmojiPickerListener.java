package com.panita.enriquecraft.discord.listeners;

import com.panita.enriquecraft.core.event.CoreEvents;
import com.panita.enriquecraft.core.framework.listener.ModListener;
import com.panita.enriquecraft.discord.service.GuildEmojis;

/**
 * Gives the list of emojis of the Discord server to a client companion as soon as it announces that it has the picker.
 */
public final class EmojiPickerListener implements ModListener {

    private final GuildEmojis emojis;

    public EmojiPickerListener(GuildEmojis emojis) {
        this.emojis = emojis;
    }

    @Override
    public void register() {
        CoreEvents.CLIENT_ANNOUNCED.register(emojis::sendTo);
    }
}
