package com.panita.enriquecraft.chat.service;

import com.panita.enriquecraft.chat.text.ChatCapability;
import com.panita.enriquecraft.chat.text.TextReplacements;
import net.minecraft.network.chat.Component;

import java.util.Map;
import java.util.Set;

/**
 * Emojis that come from outside the mod, such as the custom emojis of the Discord server: for each {@code :name:} the component that
 * draws it. A module that knows them sets the list; chat puts them in the lines of the players who may use emojis.
 */
public final class ExternalEmojis {

    private volatile Map<String, Component> pictures = Map.of();

    public Map<String, Component> pictures() {
        return pictures;
    }

    /** The text with each {@code :name:} drawn as its picture, for a sender who may use emojis; as it is for anyone else. */
    public Component applyTo(Component text, Set<ChatCapability> capabilities) {
        return capabilities.contains(ChatCapability.EMOJI) ? TextReplacements.replace(text, pictures) : text;
    }

    public void set(Map<String, Component> pictures) {
        this.pictures = Map.copyOf(pictures);
    }
}
