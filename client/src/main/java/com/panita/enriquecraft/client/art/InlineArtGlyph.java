package com.panita.enriquecraft.client.art;

import com.mojang.blaze3d.font.GlyphInfo;
import com.panita.enriquecraft.compat.ClientCompat;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;

/**
 * The one glyph of the font of an image: it draws that image, at the height of the text, and has the width the image has at that
 * height. While the image is not ready it takes the room of a letter and draws nothing, so a line that arrives before its image only
 * shifts a little when the image is there. Used on the client thread only.
 */
final class InlineArtGlyph implements GlyphSource, BakedGlyph {

    /** The width of a glyph whose image is not ready. */
    private static final float PLACEHOLDER_ADVANCE = 8.0F;
    /** The height of a line of text; a glyph taller than this is centered on the line, so it reaches above and below it without moving the text. */
    private static final float TEXT_HEIGHT = 8.0F;

    private @Nullable Identifier texture;
    private float advance = PLACEHOLDER_ADVANCE;
    private float height = TEXT_HEIGHT;
    private @Nullable GlyphRenderTypes renderTypes;
    private Runnable onDrawn = () -> { };

    /** What to do each time the glyph is drawn, so an animated image can tell it is being looked at. */
    void onDrawn(Runnable onDrawn) {
        this.onDrawn = onDrawn;
    }

    /** Makes the glyph draw the texture at the given size, in GUI pixels. */
    void show(Identifier texture, float width, float height) {
        this.texture = texture;
        this.advance = width;
        this.height = height;
        this.renderTypes = GlyphRenderTypes.createForColorTexture(texture);
    }

    /** Makes the glyph draw nothing again. */
    void hide() {
        texture = null;
        advance = PLACEHOLDER_ADVANCE;
        height = TEXT_HEIGHT;
        renderTypes = null;
    }

    @Override
    public BakedGlyph getGlyph(int codepoint) {
        return this;
    }

    @Override
    public BakedGlyph getRandomGlyph(RandomSource random, int width) {
        return this;
    }

    @Override
    public GlyphInfo info() {
        return GlyphInfo.simple(advance);
    }

    @Override
    public TextRenderable.@Nullable Styled createGlyph(float x, float y, int color, int shadowColor, Style style, float boldOffset,
                                                       float shadowOffset) {
        if (texture == null || renderTypes == null) {
            return null;
        }
        onDrawn.run();
        return ClientCompat.get().artGlyph(texture, renderTypes, advance, height, (height - TEXT_HEIGHT) / 2, x, y, color, shadowColor, shadowOffset, style);
    }
}
