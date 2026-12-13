package com.panita.enriquecraft.compat;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.resources.Identifier;

/**
 * A picture the client makes at run time and registers as a texture, whose pixels can be changed to show the next frame of an
 * animation. The game of 26.4 made textures in another way, so each version has its own implementation.
 */
public interface DynamicImage {

    /** The identifier the texture is registered under, which the screens draw it by. */
    Identifier id();

    /** The pixels, to write the next frame into before {@link #upload}. */
    NativeImage pixels();

    /** Sends the pixels to the graphics card. */
    void upload();

    /** Takes the texture away from the game. */
    void close();
}
