package com.panita.enriquecraft.discord.service;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.CRC32;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApngDecoderTest {

    private static final int RED = 0xFFFF0000;
    private static final int GREEN = 0xFF00FF00;
    private static final int BLUE = 0xFF0000FF;
    private static final int CLEAR = 0;

    /** A frame to write: its picture, where it goes, how long it stays (as the format writes it) and what is done with it. */
    private record Frame(BufferedImage image, int x, int y, int delayNumerator, int delayDenominator, int dispose, int blend) {
        static Frame at(BufferedImage image, int x, int y, int dispose) {
            return new Frame(image, x, y, 1, 10, dispose, 0);
        }
    }

    private record Chunk(String type, byte[] data) {
    }

    private static BufferedImage solid(int width, int height, int argb) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.fillRect(0, 0, width, height);
        graphics.dispose();
        return image;
    }

    private static byte[] png(BufferedImage image) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(image, "png", bytes);
        return bytes.toByteArray();
    }

    private static List<Chunk> chunks(byte[] png) {
        List<Chunk> chunks = new ArrayList<>();
        ByteBuffer buffer = ByteBuffer.wrap(png);
        buffer.position(8);
        while (buffer.remaining() >= 12) {
            int length = buffer.getInt();
            byte[] type = new byte[4];
            buffer.get(type);
            byte[] data = new byte[length];
            buffer.get(data);
            buffer.getInt();
            chunks.add(new Chunk(new String(type, StandardCharsets.ISO_8859_1), data));
        }
        return chunks;
    }

    private static byte[] imageData(BufferedImage image) throws IOException {
        ByteArrayOutputStream data = new ByteArrayOutputStream();
        chunks(png(image)).stream().filter(chunk -> chunk.type().equals("IDAT")).forEach(chunk -> data.writeBytes(chunk.data()));
        return data.toByteArray();
    }

    private static void write(ByteArrayOutputStream out, String type, byte[] data) {
        byte[] name = type.getBytes(StandardCharsets.ISO_8859_1);
        out.writeBytes(ByteBuffer.allocate(4).putInt(data.length).array());
        out.writeBytes(name);
        out.writeBytes(data);
        CRC32 crc = new CRC32();
        crc.update(name);
        crc.update(data);
        out.writeBytes(ByteBuffer.allocate(4).putInt((int) crc.getValue()).array());
    }

    private static byte[] control(int sequence, Frame frame) {
        return ByteBuffer.allocate(26).putInt(sequence).putInt(frame.image().getWidth()).putInt(frame.image().getHeight())
                .putInt(frame.x()).putInt(frame.y()).putShort((short) frame.delayNumerator()).putShort((short) frame.delayDenominator())
                .put((byte) frame.dispose()).put((byte) frame.blend()).array();
    }

    /**
     * An animated PNG of the given canvas. When {@code defaultImage} is set, it is the ordinary image data that comes before every frame
     * and is not one of them; otherwise the first frame is the ordinary image data.
     */
    private static byte[] apng(int width, int height, List<Frame> frames, BufferedImage defaultImage) throws IOException {
        byte[] header = chunks(png(solid(width, height, RED))).get(0).data();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.writeBytes(new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A});
        write(out, "IHDR", header);
        write(out, "acTL", ByteBuffer.allocate(8).putInt(frames.size()).putInt(0).array());
        int sequence = 0;
        if (defaultImage != null) {
            write(out, "IDAT", imageData(defaultImage));
        }
        for (int index = 0; index < frames.size(); index++) {
            Frame frame = frames.get(index);
            write(out, "fcTL", control(sequence++, frame));
            if (index == 0 && defaultImage == null) {
                write(out, "IDAT", imageData(frame.image()));
            } else {
                byte[] data = imageData(frame.image());
                write(out, "fdAT", ByteBuffer.allocate(4 + data.length).putInt(sequence++).put(data).array());
            }
        }
        write(out, "IEND", new byte[0]);
        return out.toByteArray();
    }

    private record Played(List<BufferedImage> canvases, List<Integer> delays) {
    }

    private static Played play(byte[] bytes) throws ImageDecoder.DecodeException {
        List<BufferedImage> canvases = new ArrayList<>();
        List<Integer> delays = new ArrayList<>();
        ApngDecoder.frames(bytes, 100, (canvas, delay) -> {
            canvases.add(canvas);
            delays.add(delay);
        });
        return new Played(canvases, delays);
    }

    @Test
    void aPngWithSeveralFramesIsAnimatedAndAPlainOneIsNot() throws Exception {
        byte[] animated = apng(4, 4, List.of(Frame.at(solid(4, 4, RED), 0, 0, 0), Frame.at(solid(4, 4, BLUE), 0, 0, 0)), null);

        assertTrue(ApngDecoder.isAnimated(animated));
        assertTrue(AnimatedImages.isAnimated(animated));
        assertFalse(ApngDecoder.isAnimated(png(solid(4, 4, RED))));
        assertFalse(AnimatedImages.isAnimated(png(solid(4, 4, RED))));
        assertFalse(ApngDecoder.isAnimated(new byte[]{1, 2, 3}));
    }

    @Test
    void theFramesAreDrawnOnTheCanvasWithTheirOwnDelays() throws Exception {
        byte[] bytes = apng(4, 4, List.of(
                new Frame(solid(4, 4, RED), 0, 0, 1, 10, 0, 0),
                new Frame(solid(2, 2, BLUE), 1, 1, 5, 0, 0, 0)), null);

        Played played = play(bytes);

        assertEquals(2, played.canvases().size());
        assertEquals(List.of(100, 50), played.delays());
        assertEquals(RED, played.canvases().get(0).getRGB(3, 3));
        // The second frame covers a part of the first, and what it does not cover is still there
        assertEquals(BLUE, played.canvases().get(1).getRGB(1, 1));
        assertEquals(RED, played.canvases().get(1).getRGB(0, 0));
    }

    @Test
    void aFrameDisposedAsBackgroundLeavesItsRectangleClearForTheNext() throws Exception {
        byte[] bytes = apng(4, 4, List.of(
                Frame.at(solid(4, 4, RED), 0, 0, 0),
                Frame.at(solid(2, 2, BLUE), 1, 1, 1),
                Frame.at(solid(1, 1, GREEN), 0, 0, 0)), null);

        BufferedImage third = play(bytes).canvases().get(2);

        assertEquals(CLEAR, third.getRGB(1, 1));
        assertEquals(GREEN, third.getRGB(0, 0));
        assertEquals(RED, third.getRGB(3, 3));
    }

    @Test
    void aFrameDisposedAsPreviousGivesBackWhatWasThereBefore() throws Exception {
        byte[] bytes = apng(4, 4, List.of(
                Frame.at(solid(4, 4, RED), 0, 0, 0),
                Frame.at(solid(2, 2, BLUE), 1, 1, 2),
                Frame.at(solid(1, 1, GREEN), 0, 0, 0)), null);

        BufferedImage third = play(bytes).canvases().get(2);

        assertEquals(RED, third.getRGB(1, 1));
        assertEquals(GREEN, third.getRGB(0, 0));
    }

    @Test
    void blendingOverKeepsWhatIsBehindATransparentPixel() throws Exception {
        BufferedImage half = solid(2, 2, CLEAR);
        byte[] bytes = apng(4, 4, List.of(
                Frame.at(solid(4, 4, RED), 0, 0, 0),
                new Frame(half, 1, 1, 1, 10, 0, 1)), null);

        assertEquals(RED, play(bytes).canvases().get(1).getRGB(1, 1));
    }

    @Test
    void theOrdinaryImageIsNotAFrameWhenItComesBeforeTheFirstFrame() throws Exception {
        byte[] bytes = apng(4, 4, List.of(Frame.at(solid(4, 4, RED), 0, 0, 0), Frame.at(solid(4, 4, BLUE), 0, 0, 0)), solid(4, 4, GREEN));

        Played played = play(bytes);

        assertEquals(2, played.canvases().size());
        assertEquals(RED, played.canvases().get(0).getRGB(0, 0));
        assertEquals(BLUE, played.canvases().get(1).getRGB(0, 0));
    }

    @Test
    void onlyTheFramesTheBudgetAllowsAreGiven() throws Exception {
        byte[] bytes = apng(4, 4, List.of(Frame.at(solid(4, 4, RED), 0, 0, 0), Frame.at(solid(4, 4, BLUE), 0, 0, 0),
                Frame.at(solid(4, 4, GREEN), 0, 0, 0)), null);

        int given = ApngDecoder.frames(bytes, 2, (canvas, delay) -> { });

        assertEquals(2, given);
    }

    @Test
    void aPictureThatIsNotAnimatedIsRefusedAsAnAnimation() throws Exception {
        ImageDecoder.DecodeException refused = assertThrows(ImageDecoder.DecodeException.class,
                () -> ApngDecoder.frames(png(solid(4, 4, RED)), 10, (canvas, delay) -> { }));

        assertEquals(ImageDecoder.Failure.UNSUPPORTED, refused.failure());
    }

    @Test
    void aFrameOutsideTheCanvasIsCorrupt() throws Exception {
        byte[] bytes = apng(4, 4, List.of(Frame.at(solid(4, 4, RED), 0, 0, 0), Frame.at(solid(2, 2, BLUE), 3, 3, 0)), null);

        ImageDecoder.DecodeException refused = assertThrows(ImageDecoder.DecodeException.class, () -> play(bytes));

        assertEquals(ImageDecoder.Failure.CORRUPT, refused.failure());
    }

    @Test
    void aTruncatedFileIsCorruptAndNeverThrowsAnythingElse() throws Exception {
        byte[] bytes = apng(4, 4, List.of(Frame.at(solid(4, 4, RED), 0, 0, 0), Frame.at(solid(4, 4, BLUE), 0, 0, 0)), null);
        byte[] cut = java.util.Arrays.copyOf(bytes, bytes.length - 30);

        assertThrows(ImageDecoder.DecodeException.class, () -> play(cut));
    }
}
