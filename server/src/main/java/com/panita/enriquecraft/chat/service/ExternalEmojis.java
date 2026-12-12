package com.panita.enriquecraft.chat.service;

import net.minecraft.network.chat.Component;

import java.util.Map;

/**
 * Emojis that come from outside the mod, such as the custom emojis of the Discord server: for each {@code :name:} the component that
 * draws it. A module that knows them sets the list; chat puts them in the lines of the players who may use emojis.
 */
public final class ExternalEmojis {

    private volatile Map<String, Component> pictures = Map.of();

    public Map<String, Component> pictures() {
        return pictures;
    }

    public void set(Map<String, Component> pictures) {
        this.pictures = Map.copyOf(pictures);
    }
}
