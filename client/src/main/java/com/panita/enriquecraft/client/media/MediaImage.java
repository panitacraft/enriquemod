package com.panita.enriquecraft.client.media;

import com.mojang.blaze3d.platform.NativeImage;
import com.panita.enriquecraft.compat.ClientCompat;
import com.panita.enriquecraft.compat.DynamicImage;
import net.minecraft.resources.Identifier;

import java.util.List;
import net.minecraft.client.Minecraft;

/**
 * An image as a texture on the graphics device, with the frames to play when it is a GIF. The frames wait as pixels in memory and
 * the next one is copied into the texture only when it is due and the image is being drawn, so an image nobody looks at costs
 * nothing. Used on the client thread only.
 */
final class MediaImage {

    /** Browsers treat a GIF frame that asks for almost no time as a tenth of a second; so does this. */
    private static final int MIN_DELAY_MS = 20;
    private static final int DEFAULT_DELAY_MS = 100;

    private final DynamicImage texture;
    private final List<int[]> frames;
    private final List<Integer> delaysMs;
    private int current;
    private long dueAt;

    MediaImage(Minecraft client, Identifier id, int width, int height, List<int[]> frames, List<Integer> delaysMs) {
        this.frames = frames;
        this.delaysMs = delaysMs;
        NativeImage pixels = new NativeImage(width, height, true);
        fill(pixels, frames.getFirst());
        this.texture = ClientCompat.get().dynamicImage(client, id, "enriquecraft media image", pixels);
    }

    Identifier id() {
        return texture.id();
    }

    /** Its size in texture pixels. */
    int width() {
        return texture.pixels().getWidth();
    }

    int height() {
        return texture.pixels().getHeight();
    }

    /** Shows the frame that is due at this moment, if the image has more than one. */
    void advance(long now) {
        if (frames.size() < 2) {
            return;
        }
        if (dueAt == 0) {
            dueAt = now + delayOf(0);
            return;
        }
        if (now < dueAt) {
            return;
        }
        // A pause (nothing drew the image) is not caught up on: one step, then the delay counts from now
        current = (current + 1) % frames.size();
        dueAt = now + delayOf(current);
        fill(texture.pixels(), frames.get(current));
        texture.upload();
    }

    void close() {
        texture.close();
    }

    private int delayOf(int frame) {
        int delay = delaysMs.get(frame);
        return delay < MIN_DELAY_MS ? DEFAULT_DELAY_MS : delay;
    }

    private static void fill(NativeImage pixels, int[] argb) {
        int w = pixels.getWidth();
        for (int y = 0; y < pixels.getHeight(); y++) {
            for (int x = 0; x < w; x++) {
                pixels.setPixel(x, y, argb[y * w + x]);
            }
        }
    }
}
