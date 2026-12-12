package com.panita.enriquecraft.discord.service;

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.zip.CRC32;

/**
 * Reads the frames of an animated PNG (APNG), which is how Discord stores most animated stickers. The JDK reads such a file as a still
 * picture, its first frame, so each frame is cut out of the file as a PNG of its own, decoded by the JDK, and drawn on a canvas the way
 * the format says: after the previous frame was disposed of as that frame asked, replacing or blending with what is there. Like every
 * picture from the network it is untrusted, so the canvas and the amount of work are limited as for a GIF, before anything is decoded.
 */
public final class ApngDecoder {

    private static final byte[] SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
    private static final int HEADER = 12;
    /** A file made of more chunks than this is not a picture someone drew. */
    private static final int MAX_CHUNKS = 50_000;
    private static final int DISPOSE_BACKGROUND = 1;
    private static final int DISPOSE_PREVIOUS = 2;
    private static final int BLEND_OVER = 1;

    private ApngDecoder() {
    }

    /** One chunk of the file: its type and its data, without the length and the checksum. */
    private record Chunk(String type, byte[] data) {
    }

    /** What an fcTL chunk says about a frame, and the compressed data that follows it. */
    private static final class Frame {
        final int width;
        final int height;
        final int x;
        final int y;
        final int delayMs;
        final int dispose;
        final int blend;
        final ByteArrayOutputStream data = new ByteArrayOutputStream();

        Frame(byte[] control) {
            width = readInt(control, 4);
            height = readInt(control, 8);
            x = readInt(control, 12);
            y = readInt(control, 16);
            int numerator = readShort(control, 20);
            int denominator = readShort(control, 22);
            // A denominator of zero means hundredths of a second
            delayMs = (int) (numerator * 1000L / (denominator == 0 ? 100 : denominator));
            dispose = control[24];
            blend = control[25];
        }
    }

    /** Whether the bytes are a PNG that says it has more than one frame, which is read from the first chunks only. */
    public static boolean isAnimated(byte[] bytes) {
        if (!hasSignature(bytes)) {
            return false;
        }
        long position = SIGNATURE.length;
        while (position + HEADER <= bytes.length) {
            int at = (int) position;
            long length = readInt(bytes, at) & 0xFFFFFFFFL;
            String type = new String(bytes, at + 4, 4, StandardCharsets.ISO_8859_1);
            if ("acTL".equals(type)) {
                return length >= 8 && at + 16 <= bytes.length && readInt(bytes, at + 8) > 1;
            }
            if ("IDAT".equals(type) || "IEND".equals(type)) {
                return false;
            }
            position += HEADER + length;
        }
        return false;
    }

    /**
     * Gives the frames in order, at most {@code maxFrames} (the rest of the picture is left out), as many as the pixel budget allows.
     *
     * @return how many frames were given
     */
    public static int frames(byte[] bytes, int maxFrames, GifDecoder.FrameConsumer consumer) throws ImageDecoder.DecodeException {
        if (!hasSignature(bytes)) {
            throw new ImageDecoder.DecodeException(ImageDecoder.Failure.UNSUPPORTED, null);
        }
        try {
            return read(bytes, maxFrames, consumer);
        } catch (RuntimeException e) {
            throw new ImageDecoder.DecodeException(ImageDecoder.Failure.CORRUPT, e);
        }
    }

    private static int read(byte[] bytes, int maxFrames, GifDecoder.FrameConsumer consumer) throws ImageDecoder.DecodeException {
        byte[] header = null;
        List<Chunk> shared = new ArrayList<>();
        List<Frame> frames = new ArrayList<>();
        boolean animated = false;
        boolean seenImageData = false;
        boolean firstIsFrame = false;
        long position = SIGNATURE.length;
        for (int count = 0; position + HEADER <= bytes.length; count++) {
            if (count > MAX_CHUNKS) {
                throw corrupt();
            }
            int at = (int) position;
            long length = readInt(bytes, at) & 0xFFFFFFFFL;
            if (length > bytes.length - position - HEADER) {
                throw corrupt();
            }
            String type = new String(bytes, at + 4, 4, StandardCharsets.ISO_8859_1);
            byte[] data = Arrays.copyOfRange(bytes, at + 8, at + 8 + (int) length);
            position += HEADER + length;
            switch (type) {
                case "IHDR" -> header = data;
                case "acTL" -> animated = true;
                case "fcTL" -> {
                    if (data.length != 26) {
                        throw corrupt();
                    }
                    frames.add(new Frame(data));
                }
                // The first frame is the ordinary image data only when its control chunk came first; otherwise that data is a
                // picture for readers that do not play animations and is not a frame
                case "IDAT" -> {
                    if (!seenImageData) {
                        firstIsFrame = !frames.isEmpty();
                        seenImageData = true;
                    }
                    if (firstIsFrame) {
                        frames.get(0).data.writeBytes(data);
                    }
                }
                case "fdAT" -> {
                    if (data.length < 4 || frames.isEmpty()) {
                        throw corrupt();
                    }
                    frames.get(frames.size() - 1).data.write(data, 4, data.length - 4);
                }
                case "IEND" -> position = bytes.length;
                default -> {
                    if (!seenImageData) {
                        shared.add(new Chunk(type, data));
                    }
                }
            }
        }
        if (header == null || header.length != 13 || !animated || frames.isEmpty()) {
            throw new ImageDecoder.DecodeException(ImageDecoder.Failure.UNSUPPORTED, null);
        }
        return draw(header, shared, frames, maxFrames, consumer);
    }

    private static int draw(byte[] header, List<Chunk> shared, List<Frame> frames, int maxFrames, GifDecoder.FrameConsumer consumer)
            throws ImageDecoder.DecodeException {
        int width = readInt(header, 0);
        int height = readInt(header, 4);
        long canvasPixels = (long) width * height;
        if (width <= 0 || height <= 0) {
            throw corrupt();
        }
        if (canvasPixels > GifDecoder.MAX_CANVAS_PIXELS) {
            throw new ImageDecoder.DecodeException(ImageDecoder.Failure.TOO_LARGE, null);
        }
        int budget = (int) Math.min(Math.min(maxFrames, GifDecoder.MAX_FRAMES), GifDecoder.MAX_TOTAL_PIXELS / canvasPixels);
        BufferedImage canvas = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        BufferedImage beforeFrame = null;
        int[] previousRect = null;
        int previousDispose = 0;
        int given = 0;
        for (int index = 0; index < Math.min(budget, frames.size()); index++) {
            Frame frame = frames.get(index);
            if (frame.width <= 0 || frame.height <= 0 || frame.x < 0 || frame.y < 0 || (long) frame.x + frame.width > width
                    || (long) frame.y + frame.height > height || frame.data.size() == 0) {
                throw corrupt();
            }
            BufferedImage picture = ImageDecoder.decode(asPng(header, shared, frame));
            if (picture.getWidth() != frame.width || picture.getHeight() != frame.height) {
                throw corrupt();
            }
            // The previous frame is disposed of before this one is drawn
            if (previousDispose == DISPOSE_BACKGROUND && previousRect != null) {
                GifDecoder.clear(canvas, previousRect);
            } else if (previousDispose == DISPOSE_PREVIOUS && beforeFrame != null) {
                canvas = GifDecoder.copy(beforeFrame);
            }
            // A first frame that asks to be restored to what was before it has nothing to go back to: the format treats it as the background
            int dispose = index == 0 && frame.dispose == DISPOSE_PREVIOUS ? DISPOSE_BACKGROUND : frame.dispose;
            beforeFrame = dispose == DISPOSE_PREVIOUS ? GifDecoder.copy(canvas) : null;

            Graphics2D graphics = canvas.createGraphics();
            try {
                graphics.setComposite(frame.blend == BLEND_OVER ? AlphaComposite.SrcOver : AlphaComposite.Src);
                graphics.drawImage(picture, frame.x, frame.y, null);
            } finally {
                graphics.dispose();
            }
            consumer.accept(GifDecoder.copy(canvas), frame.delayMs);
            given++;
            previousDispose = dispose;
            previousRect = new int[]{frame.x, frame.y, frame.width, frame.height};
        }
        return given;
    }

    /** One frame as a PNG that the JDK reads: the header with the size of the frame, what the file shares (palette, transparency), the data. */
    private static byte[] asPng(byte[] header, List<Chunk> shared, Frame frame) {
        byte[] frameHeader = header.clone();
        writeInt(frameHeader, 0, frame.width);
        writeInt(frameHeader, 4, frame.height);
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        png.writeBytes(SIGNATURE);
        writeChunk(png, "IHDR", frameHeader);
        shared.forEach(chunk -> writeChunk(png, chunk.type(), chunk.data()));
        writeChunk(png, "IDAT", frame.data.toByteArray());
        writeChunk(png, "IEND", new byte[0]);
        return png.toByteArray();
    }

    private static void writeChunk(ByteArrayOutputStream out, String type, byte[] data) {
        byte[] name = type.getBytes(StandardCharsets.ISO_8859_1);
        byte[] number = new byte[4];
        writeInt(number, 0, data.length);
        out.writeBytes(number);
        out.writeBytes(name);
        out.writeBytes(data);
        CRC32 crc = new CRC32();
        crc.update(name);
        crc.update(data);
        writeInt(number, 0, (int) crc.getValue());
        out.writeBytes(number);
    }

    private static boolean hasSignature(byte[] bytes) {
        if (bytes.length < SIGNATURE.length) {
            return false;
        }
        for (int index = 0; index < SIGNATURE.length; index++) {
            if (bytes[index] != SIGNATURE[index]) {
                return false;
            }
        }
        return true;
    }

    private static ImageDecoder.DecodeException corrupt() {
        return new ImageDecoder.DecodeException(ImageDecoder.Failure.CORRUPT, null);
    }

    private static int readInt(byte[] bytes, int at) {
        return (bytes[at] & 0xFF) << 24 | (bytes[at + 1] & 0xFF) << 16 | (bytes[at + 2] & 0xFF) << 8 | (bytes[at + 3] & 0xFF);
    }

    private static int readShort(byte[] bytes, int at) {
        return (bytes[at] & 0xFF) << 8 | (bytes[at + 1] & 0xFF);
    }

    private static void writeInt(byte[] bytes, int at, int value) {
        bytes[at] = (byte) (value >>> 24);
        bytes[at + 1] = (byte) (value >>> 16);
        bytes[at + 2] = (byte) (value >>> 8);
        bytes[at + 3] = (byte) value;
    }
}
