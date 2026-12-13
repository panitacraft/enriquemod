package com.panita.enriquecraft.compat;

import com.mojang.blaze3d.platform.NativeImage;
import com.panita.enriquecraft.core.compat.GameVersions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

/**
 * What the client companion needs from the game and the game changed between 26.3 and 26.4: how pictures are drawn, how a texture is
 * made at run time, how a glyph is described to the font and what a widget or a screen is asked to draw. The mod is compiled against
 * 26.3 and has one implementation of this for each version in the compat projects, compiled against the version it serves;
 * {@link #get} returns the one for the game that is running.
 */
public interface ClientCompat {

    /** The implementation for the running game. */
    static ClientCompat get() {
        return Holder.INSTANCE;
    }

    /** The position of the mouse in GUI pixels, which 26.4 keeps in the graphics and 26.3 hands to every call that draws. */
    int mouseX(GuiGraphicsExtractor graphics);

    int mouseY(GuiGraphicsExtractor graphics);

    float partialTick(GuiGraphicsExtractor graphics);

    /** Draws a region of a texture with the game's pipeline for pictures. */
    void blit(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, float u, float v, int width, int height, int regionWidth,
              int regionHeight, int textureWidth, int textureHeight, int argb);

    /** Draws a sprite of the game's GUI atlas, such as the sprite of a button. */
    void blitSprite(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height);

    /** Plays the sound of pressing a button. */
    void playButtonClick();

    /** Makes a texture of the picture and registers it under the identifier. */
    DynamicImage dynamicImage(Minecraft client, Identifier id, String label, NativeImage picture);

    /**
     * The glyph that draws the texture at the given size in a line of text.
     *
     * @param lift how far the glyph is moved up so it is centered on the line, which it reaches above and below
     */
    TextRenderable.Styled artGlyph(Identifier texture, GlyphRenderTypes renderTypes, float width, float height, float lift, float x, float y,
                                   int color, int shadowColor, float shadowOffset, Style style);

    /** Draws over a screen after it has drawn itself. */
    void afterExtract(Screen screen, ScreenDraw draw);

    /** Shows or hides a widget; a field in 26.3, protected in 26.4. */
    void setVisible(AbstractWidget widget, boolean visible);

    /** Picks the implementation by the game that is running; it is only looked up when it is first needed. */
    final class Holder {

        private static final String PACKAGE = "com.panita.enriquecraft.compat.client.";
        static final ClientCompat INSTANCE = load();

        private Holder() {
        }

        private static ClientCompat load() {
            String name = PACKAGE + (GameVersions.isAtLeast("26.4") ? "ClientCompat264" : "ClientCompat263");
            try {
                return (ClientCompat) Class.forName(name).getDeclaredConstructor().newInstance();
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("The compat classes of the client are missing from the jar: " + name, e);
            }
        }
    }
}
