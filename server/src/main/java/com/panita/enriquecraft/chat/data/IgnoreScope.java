package com.panita.enriquecraft.chat.data;

/** What a player chose to ignore of another: what they say in chat, the private messages they send, or both. */
public enum IgnoreScope {
    ALL, CHAT, PRIVATE;

    public boolean coversChat() {
        return this != PRIVATE;
    }

    public boolean coversPrivate() {
        return this != CHAT;
    }
}
