package com.panita.enriquecraft.compat.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.panita.enriquecraft.compat.DynamicImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

/** A {@link DynamicImage} made with the game's dynamic texture, which 26.3 has. */
final class DynamicImage263 implements DynamicImage {

    private final TextureManager textures;
    private final Identifier id;
    private final DynamicTexture texture;

    DynamicImage263(TextureManager textures, Identifier id, String label, NativeImage picture) {
        this.textures = textures;
        this.id = id;
        this.texture = new DynamicTexture(() -> label, picture);
        textures.register(id, texture);
    }

    @Override
    public Identifier id() {
        return id;
    }

    @Override
    public NativeImage pixels() {
        return texture.getPixels();
    }

    @Override
    public void upload() {
        texture.upload();
    }

    @Override
    public void close() {
        textures.release(id);
    }
}
