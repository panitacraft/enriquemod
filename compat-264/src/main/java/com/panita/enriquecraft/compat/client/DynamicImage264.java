package com.panita.enriquecraft.compat.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.panita.enriquecraft.compat.DynamicImage;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

/**
 * A {@link DynamicImage} for 26.4, which has no dynamic texture: the picture is put on the graphics card as a texture of its own, handed
 * to the texture manager as the texture of the identifier, and written again each time a new frame is uploaded.
 */
final class DynamicImage264 implements DynamicImage {

    private final TextureManager textures;
    private final Identifier id;
    private final NativeImage picture;
    private final TextureResources resources;

    DynamicImage264(TextureManager textures, Identifier id, String label, NativeImage picture) {
        this.textures = textures;
        this.id = id;
        this.picture = picture;
        this.resources = TextureResources.from2dImage(() -> label, picture);
        textures.registerProvider(id, new ExternalTextureProvider(resources));
    }

    @Override
    public Identifier id() {
        return id;
    }

    @Override
    public NativeImage pixels() {
        return picture;
    }

    @Override
    public void upload() {
        picture.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), resources.texture());
    }

    @Override
    public void close() {
        textures.release(id);
        picture.close();
    }
}
