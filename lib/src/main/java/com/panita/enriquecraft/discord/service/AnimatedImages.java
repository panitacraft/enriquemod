package com.panita.enriquecraft.discord.service;

/**
 * Tells whether a picture from the network is an animation, as a GIF or an animated PNG (the formats of Discord's animated stickers),
 * and reads its frames with the decoder of its format.
 */
public final class AnimatedImages {

    private AnimatedImages() {
    }

    /** Whether the bytes are a GIF or a PNG with several frames; anything else is a still picture. */
    public static boolean isAnimated(byte[] bytes) {
        return isGif(bytes) || ApngDecoder.isAnimated(bytes);
    }

    /**
     * Gives the frames of an animation in order, at most {@code maxFrames}, as many as the pixel budget allows.
     *
     * @return how many frames were given
     */
    public static int frames(byte[] bytes, int maxFrames, GifDecoder.FrameConsumer consumer) throws ImageDecoder.DecodeException {
        return isGif(bytes) ? GifDecoder.frames(bytes, maxFrames, consumer) : ApngDecoder.frames(bytes, maxFrames, consumer);
    }

    private static boolean isGif(byte[] bytes) {
        return bytes.length > 6 && bytes[0] == 'G' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == '8';
    }
}
