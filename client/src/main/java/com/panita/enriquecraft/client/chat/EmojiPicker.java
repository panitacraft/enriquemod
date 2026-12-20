package com.panita.enriquecraft.client.chat;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import com.panita.enriquecraft.client.art.InlineArtTextures;
import com.panita.enriquecraft.client.media.MediaImageSettings;
import com.panita.enriquecraft.compat.ClientCompat;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * A button above the chat input that opens a panel with the custom emojis of the Discord server, each with its picture; picking one
 * writes {@code :name:} in the message, which the server draws as the picture for everyone who may use emojis and the bot turns into
 * the emoji of Discord. The button looks like the game's own and shows a random emoji each time the chat opens. It is only drawn on
 * top of the chat screen and takes the clicks on its own area, so the screen itself is not changed. The player can turn it off in
 * {@code config/enriquecraft-client.properties} with {@code emojiPicker=false}.
 * <p>
 * Every emoji is drawn as one square picture of exactly {@link #ICON} pixels inside a cell of {@link #CELL}, never as a character of
 * the text: text draws a shadow and keeps the margins of the image, which made each picture reach beyond its cell, so the cell, the
 * highlight and the click are one and the same area.
 */
public final class EmojiPicker {

    /** The button is as large as one of the game's, which is also what the No Chat Reports button is. */
    private static final int BUTTON = 20;
    /** The picture of the button, centered in it. */
    private static final int BUTTON_ICON = 14;
    /** The place of a button above the chat input, from the right and the bottom of the screen: where No Chat Reports puts its own. */
    private static final int RIGHT_MARGIN = 3;
    private static final int BUTTON_BOTTOM = 37;
    private static final int GAP = 2;

    private static final int CELL = 20;
    private static final int ICON = 16;
    private static final int COLUMNS = 7;
    private static final int ROWS = 5;
    private static final int PADDING = 4;
    private static final int PANEL_WIDTH = COLUMNS * CELL + 2 * PADDING;
    private static final int PANEL_HEIGHT = ROWS * CELL + 2 * PADDING;

    private static final Identifier BUTTON_SPRITE = Identifier.withDefaultNamespace("widget/button");
    private static final Identifier BUTTON_SPRITE_HIGHLIGHTED = Identifier.withDefaultNamespace("widget/button_highlighted");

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
        /** Whether a button of another mod (No Chat Reports) is already in the corner, so this one goes beside it. */
        private final boolean beside;
        private boolean open;
        private int firstRow;
        /** The emoji the button shows, picked the first time the list is there among those fetched when it arrived; -1 until then. */
        private int shown = -1;

        Panel(ChatScreen screen) {
            this.screen = screen;
            this.beside = screen.children().stream().anyMatch(child -> child instanceof AbstractWidget widget && inCorner(widget));
            ClientCompat.get().afterExtract(screen, this::draw);
            ScreenMouseEvents.allowMouseClick(screen).register((current, event) -> click(event.x(), event.y()));
            ScreenMouseEvents.allowMouseScroll(screen).register((current, mouseX, mouseY, horizontal, vertical) -> scroll(mouseX, mouseY, vertical));
        }

        // ---- places

        private boolean inCorner(AbstractWidget widget) {
            int left = screen.width - RIGHT_MARGIN - BUTTON;
            return widget.getX() < left + BUTTON && widget.getX() + widget.getWidth() > left
                    && widget.getY() < buttonY() + BUTTON && widget.getY() + widget.getHeight() > buttonY();
        }

        private int buttonX() {
            return screen.width - RIGHT_MARGIN - BUTTON - (beside ? BUTTON + GAP : 0);
        }

        private int buttonY() {
            return screen.height - BUTTON_BOTTOM;
        }

        private int panelX() {
            return screen.width - PANEL_WIDTH - RIGHT_MARGIN;
        }

        private int panelY() {
            return buttonY() - PANEL_HEIGHT - GAP;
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
            double relativeX = x - panelX() - PADDING;
            double relativeY = y - panelY() - PADDING;
            if (relativeX < 0 || relativeY < 0) {
                return -1;
            }
            int column = (int) relativeX / CELL;
            int row = (int) relativeY / CELL;
            if (column >= COLUMNS || row >= ROWS) {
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
                ClientCompat.get().playButtonClick();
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
            boolean hovered = overButton(mouseX, mouseY);
            ClientCompat.get().blitSprite(graphics, hovered || open ? BUTTON_SPRITE_HIGHLIGHTED : BUTTON_SPRITE,
                    buttonX(), buttonY(), BUTTON, BUTTON);
            drawButtonIcon(graphics, font, emojis);
            if (hovered && !open) {
                tooltip(graphics, font, Component.translatable("enriquecraft.emoji.button"), mouseX, mouseY);
            }
            if (hovered || emojiAt(mouseX, mouseY) >= 0) {
                graphics.requestCursor(CursorTypes.POINTING_HAND);
            }
            if (open) {
                drawPanel(graphics, font, emojis, mouseX, mouseY);
            }
        }

        /** The random emoji, or a smiley while its picture is still loading or when it could not be. */
        private void drawButtonIcon(GuiGraphicsExtractor graphics, Font font, List<GuildEmojis.Emoji> emojis) {
            if (shown < 0 || shown >= emojis.size()) {
                // Only from the ones fetched when the list arrived, so the picture is there when the chat opens
                shown = ThreadLocalRandom.current().nextInt(Math.min(emojis.size(), GuildEmojis.PREFETCH));
            }
            int x = buttonX() + (BUTTON - BUTTON_ICON) / 2;
            int y = buttonY() + (BUTTON - BUTTON_ICON) / 2;
            if (!drawEmoji(graphics, emojis.get(shown), x, y, BUTTON_ICON)) {
                graphics.centeredText(font, "☺", buttonX() + BUTTON / 2, buttonY() + (BUTTON - font.lineHeight) / 2 + 1, 0xFFFFFFFF);
            }
        }

        private void drawPanel(GuiGraphicsExtractor graphics, Font font, List<GuildEmojis.Emoji> emojis, int mouseX, int mouseY) {
            graphics.fill(panelX(), panelY(), panelX() + PANEL_WIDTH, panelY() + PANEL_HEIGHT, 0xE0101010);
            graphics.outline(panelX(), panelY(), PANEL_WIDTH, PANEL_HEIGHT, 0xFF555555);
            int hovered = emojiAt(mouseX, mouseY);
            int cells = 0;
            int drawn = 0;
            int failed = 0;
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
                    cells++;
                    if (drawEmoji(graphics, emojis.get(index), x + (CELL - ICON) / 2, y + (CELL - ICON) / 2, ICON)) {
                        drawn++;
                    } else if (InlineArtTextures.failed(emojis.get(index).artId())) {
                        failed++;
                    }
                }
            }
            if (drawn == 0) {
                // Nothing to look at yet: say why, so the panel does not look empty
                // Broken into lines, since the text in some languages is wider than the panel
                List<FormattedCharSequence> lines = font.split(
                        Component.translatable(failed == cells ? "enriquecraft.emoji.failed" : "enriquecraft.emoji.loading"), PANEL_WIDTH - 2 * PADDING);
                int top = panelY() + (PANEL_HEIGHT - lines.size() * font.lineHeight) / 2;
                for (int line = 0; line < lines.size(); line++) {
                    graphics.centeredText(font, lines.get(line), panelX() + PANEL_WIDTH / 2, top + line * font.lineHeight, 0xFFAAAAAA);
                }
            }
            if (hovered >= 0) {
                tooltip(graphics, font, Component.literal(":" + emojis.get(hovered).name() + ":"), mouseX, mouseY);
            }
        }

        /**
         * Draws the picture of an emoji as a square of {@code size} GUI pixels whose top left corner is at the given place. Its texture
         * has one pixel for each pixel of the screen, so nothing is resampled.
         *
         * @return false when the picture is not ready, in which case nothing was drawn
         */
        private static boolean drawEmoji(GuiGraphicsExtractor graphics, GuildEmojis.Emoji emoji, int x, int y, int size) {
            int side = size * Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
            Optional<InlineArtTextures.Icon> icon = InlineArtTextures.icon(emoji.artId(), side, true);
            if (icon.isEmpty()) {
                return false;
            }
            int texture = icon.get().side();
            ClientCompat.get().blit(graphics, icon.get().texture(), x, y, 0.0F, 0.0F, size, size, texture, texture, texture, texture,
                    ARGB.white(1.0F));
            return true;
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
    }
}
