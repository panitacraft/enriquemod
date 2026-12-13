package com.panita.enriquecraft.compat.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.client.gui.font.PlainTextRenderable;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4fc;

/** The glyph of an image in a line of text, as 26.3 describes it to the font. */
record ArtGlyph263(Identifier texture, GlyphRenderTypes renderTypes, float width, float height, float lift, float x, float y, int color,
                   int shadowColor, float shadowOffset, Style style) implements PlainTextRenderable {

    @Override
    public void renderSprite(Matrix4fc pose, VertexConsumer buffer, int packedLightCoords, float offsetX, float offsetY, float z, int color) {
        float x0 = offsetX + left();
        float x1 = offsetX + right();
        float y0 = offsetY + top() - lift;
        float y1 = y0 + height;
        buffer.addVertex(pose, x0, y0, z).setUv(0, 0).setColor(color).setLight(packedLightCoords);
        buffer.addVertex(pose, x0, y1, z).setUv(0, 1).setColor(color).setLight(packedLightCoords);
        buffer.addVertex(pose, x1, y1, z).setUv(1, 1).setColor(color).setLight(packedLightCoords);
        buffer.addVertex(pose, x1, y0, z).setUv(1, 0).setColor(color).setLight(packedLightCoords);
    }

    @Override
    public RenderType renderType(Font.DisplayMode displayMode) {
        return renderTypes.select(displayMode);
    }

    @Override
    public RenderPipeline guiPipeline() {
        return renderTypes.guiPipeline();
    }

    @Override
    public GpuTextureView textureView() {
        return Minecraft.getInstance().getTextureManager().getTexture(texture).getTextureView();
    }
}
