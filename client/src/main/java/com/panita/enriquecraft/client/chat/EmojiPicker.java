package com.panita.enriquecraft.client.chat;

import com.panita.enriquecraft.client.art.InlineArtTextures;
import com.panita.enriquecraft.client.media.MediaImageSettings;
import com.panita.enriquecraft.core.network.NetworkProtocol;
import com.panita.enriquecraft.core.art.ArtLinks;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

import java.util.List;

/**
 * A button in the chat that opens a panel with the custom emojis of the Discord server, each with its picture; picking one writes
 * {@code :name:} in the message, which the server draws as the picture for everyone who may use emojis and the bot turns into the
 * emoji of Discord. It is only drawn on top of the chat screen and takes the clicks on its own area, so the screen itself is not
 * changed. The player can turn it off in {@code config/enriquecraft-client.properties} with {@code emojiPicker=false}.
 */
public final class EmojiPicker {

    private static final int BUTTON = 12;
    private static final int CELL = 22;
    private static final int COLUMNS = 7;
    private static final int ROWS = 5;
    private static final int PADDING = 4;
    private static final int PANEL_WIDTH = COLUMNS * CELL + 2 * PADDING;
    private static final int PANEL_HEIGHT = ROWS * CELL + 2 * PADDING;
    /** The emoji is drawn a little larger than the art the text uses, which is at most 12 pixels tall. */
    private static final float ICON_SCALE = 1.5F;
    private static final String GLYPH = "\uE000";

    private EmojiPicker() {
    }

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof ChatScreen chat && MediaImageSettings.emojiPicker()) {
                new Panel(chat);
            }
        });
    }

    /** The picker of one chat screen; it lives as long as that screen does. */
    private static final class Panel {

        private final ChatScreen screen;
        private boolean open;
        private int firstRow;

        Panel(ChatScreen screen) {
            this.screen = screen;
            ScreenEvents.afterExtract(screen).register((current, graphics, mouseX, mouseY, tickDelta) -> draw(graphics, mouseX, mouseY));
            ScreenMouseEvents.allowMouseClick(screen).register((current, event) -> click(event.x(), event.y()));
            ScreenMouseEvents.allowMouseScroll(screen).register((current, mouseX, mouseY, horizontal, vertical) -> scroll(mouseX, mouseY, vertical));
        }

        // ---- places

        private int buttonX() {
            return screen.width - BUTTON - 4;
        }

        private int buttonY() {
            return screen.height - BUTTON - 2;
        }

        private int panelX() {
            return screen.width - PANEL_WIDTH - 2;
        }

        private int panelY() {
            return buttonY() - PANEL_HEIGHT - 2;
        }

        private static boolean inside(double x, double y, int left, int top, int width, int height) {
            return x >= left && x < left + width && y >= top && y < top + height;
        }

        private boolean overButton(double x, double y) {
            return inside(x, y, buttonX(), buttonY(), BUTTON, BUTTON);
        }

        private boolean overPanel(double x, double y) {
            return open && inside(x, y, panelX(), panelY(), PANEL_WIDTH, PANEL_HEIGHT);
        }

        private int rows() {
            return (GuildEmojis.all().size() + COLUMNS - 1) / COLUMNS;
        }

        /** The emoji under the mouse, or -1. */
        private int emojiAt(double x, double y) {
            if (!overPanel(x, y)) {
                return -1;
            }
            int column = (int) (x - panelX() - PADDING) / CELL;
            int row = (int) (y - panelY() - PADDING) / CELL;
            if (x < panelX() + PADDING || y < panelY() + PADDING || column >= COLUMNS || row >= ROWS) {
                return -1;
            }
            int index = (firstRow + row) * COLUMNS + column;
            return index < GuildEmojis.all().size() ? index : -1;
        }

        // ---- events

        private boolean click(double x, double y) {
            if (GuildEmojis.all().isEmpty()) {
                return true;
            }
            if (overButton(x, y)) {
                open = !open;
                if (open) {
                    GuildEmojis.all().forEach(emoji -> InlineArtTextures.expect(emoji.artId(), emoji.artUrl()));
                }
                return false;
            }
            if (!open) {
                return true;
            }
            int index = emojiAt(x, y);
            if (index >= 0) {
                screen.insertText(":" + GuildEmojis.all().get(index).name() + ": ", false);
                open = false;
                return false;
            }
            if (overPanel(x, y)) {
                return false;
            }
            // A click elsewhere closes the panel and still reaches the chat, so a link in it can be clicked
            open = false;
            return true;
        }

        private boolean scroll(double x, double y, double vertical) {
            if (!overPanel(x, y)) {
                return true;
            }
            firstRow = Math.max(0, Math.min(Math.max(0, rows() - ROWS), firstRow - (int) Math.signum(vertical)));
            return false;
        }

        // ---- drawing

        private void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
            List<GuildEmojis.Emoji> emojis = GuildEmojis.all();
            if (emojis.isEmpty()) {
                return;
            }
            Font font = Minecraft.getInstance().font;
            graphics.fill(buttonX(), buttonY(), buttonX() + BUTTON, buttonY() + BUTTON, overButton(mouseX, mouseY) ? 0xFF555555 : 0xC0000000);
            graphics.outline(buttonX(), buttonY(), BUTTON, BUTTON, 0xFF777777);
            graphics.text(font, glyph(emojis.get(0)), buttonX() + 1, buttonY() + 2, 0xFFFFFFFF);
            if (overButton(mouseX, mouseY) && !open) {
                tooltip(graphics, font, Component.translatable("enriquecraft.emoji.button"), mouseX, mouseY);
            }
            if (open) {
                drawPanel(graphics, font, emojis, mouseX, mouseY);
            }
        }

        private void drawPanel(GuiGraphicsExtractor graphics, Font font, List<GuildEmojis.Emoji> emojis, int mouseX, int mouseY) {
            graphics.fill(panelX(), panelY(), panelX() + PANEL_WIDTH, panelY() + PANEL_HEIGHT, 0xE0101010);
            graphics.outline(panelX(), panelY(), PANEL_WIDTH, PANEL_HEIGHT, 0xFF555555);
            int hovered = emojiAt(mouseX, mouseY);
            // The last row is not always full; what is left of it is simply not drawn
            for (int row = 0; row < ROWS; row++) {
                for (int column = 0; column < COLUMNS; column++) {
                    int index = (firstRow + row) * COLUMNS + column;
                    if (index >= emojis.size()) {
                        break;
                    }
                    int x = panelX() + PADDING + column * CELL;
                    int y = panelY() + PADDING + row * CELL;
                    if (index == hovered) {
                        graphics.fill(x, y, x + CELL, y + CELL, 0x60FFFFFF);
                    }
                    graphics.pose().pushMatrix();
                    graphics.pose().translate(x + 2, y + 2);
                    graphics.pose().scale(ICON_SCALE, ICON_SCALE);
                    graphics.text(font, glyph(emojis.get(index)), 0, 0, 0xFFFFFFFF);
                    graphics.pose().popMatrix();
                }
            }
            if (hovered >= 0) {
                tooltip(graphics, font, Component.literal(":" + emojis.get(hovered).name() + ":"), mouseX, mouseY);
            }
        }

        /**
         * A tooltip drawn here: the game's own is put together before this screen's extra drawing runs, so one asked for from here is
         * never shown.
         */
        private void tooltip(GuiGraphicsExtractor graphics, Font font, Component text, int mouseX, int mouseY) {
            int width = font.width(text);
            int x = Math.max(2, Math.min(mouseX + 8, screen.width - width - 6));
            int y = Math.max(2, mouseY - 16);
            graphics.fill(x - 3, y - 3, x + width + 3, y + font.lineHeight + 3, 0xF0100010);
            graphics.outline(x - 3, y - 3, width + 6, font.lineHeight + 6, 0xFF5000A0);
            graphics.text(font, text, x, y, 0xFFFFFFFF);
        }

        /** The one glyph of the font of the picture; it draws nothing until the picture is loaded. */
        private static Component glyph(GuildEmojis.Emoji emoji) {
            Identifier font = Identifier.fromNamespaceAndPath(NetworkProtocol.NAMESPACE, ArtLinks.FONT_PATH + emoji.artId());
            return Component.literal(GLYPH).withStyle(style -> style.withFont(new FontDescription.Resource(font)).withColor(0xFFFFFF));
        }
    }
}
