package com.panita.enriquecraft.compat.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.panita.enriquecraft.compat.ClientCompat;
import com.panita.enriquecraft.compat.DynamicImage;
import com.panita.enriquecraft.compat.ScreenDraw;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

/** {@link ClientCompat} for Minecraft 26.3. */
public final class ClientCompat263 implements ClientCompat {

    @Override
    public int mouseX(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        return (int) (client.mouseHandler.xpos() * client.getWindow().getGuiScaledWidth() / client.getWindow().getScreenWidth());
    }

    @Override
    public int mouseY(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        return (int) (client.mouseHandler.ypos() * client.getWindow().getGuiScaledHeight() / client.getWindow().getScreenHeight());
    }

    @Override
    public float partialTick(GuiGraphicsExtractor graphics) {
        return Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
    }

    @Override
    public void blit(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, float u, float v, int width, int height, int regionWidth,
                     int regionHeight, int textureWidth, int textureHeight, int argb) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, regionWidth, regionHeight, textureWidth, textureHeight, argb);
    }

    @Override
    public void blitSprite(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height);
    }

    @Override
    public void playButtonClick() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    @Override
    public DynamicImage dynamicImage(Minecraft client, Identifier id, String label, NativeImage picture) {
        return new DynamicImage263(client.getTextureManager(), id, label, picture);
    }

    @Override
    public TextRenderable.Styled artGlyph(Identifier texture, GlyphRenderTypes renderTypes, float width, float height, float lift, float x, float y,
                                          int color, int shadowColor, float shadowOffset, Style style) {
        return new ArtGlyph263(texture, renderTypes, width, height, lift, x, y, color, shadowColor, shadowOffset, style);
    }

    @Override
    public void afterExtract(Screen screen, ScreenDraw draw) {
        ScreenEvents.afterExtract(screen).register((current, graphics, mouseX, mouseY, tickDelta) -> draw.draw(graphics, mouseX, mouseY));
    }

    @Override
    public void setVisible(AbstractWidget widget, boolean visible) {
        widget.visible = visible;
    }
}
