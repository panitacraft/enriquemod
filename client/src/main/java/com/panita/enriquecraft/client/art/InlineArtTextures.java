package com.panita.enriquecraft.client.art;

import com.mojang.blaze3d.platform.NativeImage;
import com.panita.enriquecraft.compat.ClientCompat;
import com.panita.enriquecraft.compat.DynamicImage;
import com.panita.enriquecraft.core.network.NetworkProtocol;
import com.panita.enriquecraft.core.art.ArtLinks;
import com.panita.enriquecraft.discord.service.GifDecoder;
import com.panita.enriquecraft.discord.service.ImageDecoder;
import com.panita.enriquecraft.discord.service.ImageFetcher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * The images the server announced for glyphs of the chat, and the textures made from them. Only an address the server announced is
 * ever fetched, and only from a host this client trusts on its own. The download and the scaling run on a worker, the texture is made
 * on the client thread, which owns the graphics device.
 * <p>
 * The glyph of an image is the one character of the font {@code enriquecraft:art/<id>}; the client's font code asks here for it
 * (see {@code FontManagerGlyphMixin}). Images are kept until the player leaves the server: they are small, and the server announces
 * each one only once.
 */
public final class InlineArtTextures {

    private static final Logger LOGGER = LoggerFactory.getLogger(InlineArtTextures.class);

    /** The height of a glyph in GUI pixels, a little more than the text (see InlineArtGlyph). Its texture has one pixel per screen pixel, so nothing is resampled. */
    private static final int HEIGHT = 10;
    /** Art at least this many times wider than tall (a rank's label) is drawn only as tall as the text, since its width already covers more of the line than an emblem does. */
    private static final int WIDE_RATIO = 2;
    private static final int WIDE_HEIGHT = 8;
    private static final int MAX_WIDTH = 64;
    /** Pixels this transparent or more count as empty when the margins of an image are cut. */
    private static final int MARGIN_ALPHA = 8;
    private static final int MAX_IMAGES = 256;
    /** A fetch that fails is tried again a few times, as the network may only have hiccuped; the server announces an image once. */
    private static final int MAX_ATTEMPTS = 3;
    private static final int RETRY_SECONDS = 4;
    private static final int MAX_BYTES = 2 * 1024 * 1024;
    /** An animated image keeps at most this many frames; the animation then loops over the ones kept. */
    private static final int MAX_ANIMATION_FRAMES = 40;
    /** How many pixels the frames of all the animated images may take (32 MB); the ones past it show their first frame. */
    private static final long MAX_ANIMATION_PIXELS = 8L * 1024 * 1024;
    /** The longest side the frames of an animated picture are kept at; the panel of emojis is what draws them, small. */
    private static final int MAX_ICON_FRAME_SIDE = 64;
    /** An animation only moves while something drew it this recently, so an image nobody looks at costs nothing. */
    private static final long DRAWN_WINDOW_MS = 500;
    /** A GIF frame that asks for almost no time is shown for a tenth of a second, as browsers do. */
    private static final int MIN_DELAY_MS = 20;
    private static final int DEFAULT_DELAY_MS = 100;
    /** The longest side of the picture an item is drawn as: emblems are shown at 32 pixels at most, at any GUI scale. */
    static final int ICON_SIDE = 128;

    /** What the client knows about the image of one glyph. */
    private static final class Entry {
        final InlineArtGlyph glyph = new InlineArtGlyph();
        boolean requested;
        int attempts;
        /** Every attempt failed, so the image is not coming. */
        boolean failed;
        Identifier texture;
        /** The picture of an item, a square; its textures are made at the sizes it is drawn at. */
        BufferedImage iconSource;
        /** How much of a tile the picture takes when it is not stretched to fill it; see {@link #iconFraction}. */
        float iconFraction = 1.0F;
        final Map<IconKey, DynamicImage> icons = new HashMap<>();
        /** The image without its transparent margins, kept to make the glyph again when the GUI scale changes. */
        BufferedImage trimmed;
        /** The GUI scale the glyph texture was made for. */
        int scale;
        boolean rebuilding;
        /** How tall the address asked for the art to be drawn, in GUI pixels, if it did. */
        OptionalInt size = OptionalInt.empty();
        /** The frames of an animated image as pixels, and how long each stays; empty for a still one. */
        List<Pixels> frames = List.of();
        /** The same frames as the picture of an item, scaled to the size it is drawn at when they are shown. */
        List<BufferedImage> iconFrames = List.of();
        List<Integer> delaysMs = List.of();
        DynamicImage dynamic;
        int frame;
        long dueAt;
        long drawnAt;
        long iconDrawnAt;

        Entry() {
            glyph.onDrawn(() -> drawnAt = System.currentTimeMillis());
        }
    }

    private record Pixels(int width, int height, int[] argb) {
    }

    /** @param trimmed null for an animated image, whose frames cannot be cut to a box of their own and made again at another GUI scale */
    /** One texture of an item's picture: the side it is drawn at, and whether the picture fills it. */
    private record IconKey(int side, boolean fill) {
    }

    private record Prepared(Pixels glyph, BufferedImage icon, float iconFraction, BufferedImage trimmed, int scale, List<Pixels> frames,
                            List<BufferedImage> iconFrames, List<Integer> delaysMs) {

        long animationPixels() {
            return frames.stream().mapToLong(frame -> frame.argb().length).sum()
                    + iconFrames.stream().mapToLong(frame -> (long) frame.getWidth() * frame.getHeight()).sum();
        }
    }

    private static final Map<String, Entry> ENTRIES = new HashMap<>();
    /** The textures made here, by the identifier they are registered under, so releasing one also frees its picture. */
    private static final Map<Identifier, DynamicImage> IMAGES = new HashMap<>();
    /** How many pixels of {@link #MAX_ANIMATION_PIXELS} are taken. */
    private static long animationPixels;
    /** Counts the glyphs that got their image, so a screen laid out before it can lay itself out again. */
    private static int generation;
    private static final ExecutorService WORKER = Executors.newFixedThreadPool(2, task -> {
        Thread thread = new Thread(task, "enriquecraft-inline-art");
        thread.setDaemon(true);
        return thread;
    });
    private static final ImageFetcher FETCHER = new ImageFetcher(WORKER, MAX_BYTES, Duration.ofSeconds(8));

    private InlineArtTextures() {
    }

    /** Changes whenever an image becomes ready: text laid out before that was measured with the room of a letter for it. */
    public static int generation() {
        return generation;
    }

    /** The glyphs of a font of this mod's images, when the description is one; the client's font code calls this for every font it draws. */
    public static Optional<GlyphSource> sourceFor(FontDescription description) {
        if (description instanceof FontDescription.Resource resource && NetworkProtocol.NAMESPACE.equals(resource.id().getNamespace())
                && resource.id().getPath().startsWith(ArtLinks.FONT_PATH)) {
            String id = resource.id().getPath().substring(ArtLinks.FONT_PATH.length());
            if (ArtLinks.isId(id)) {
                Entry entry = entry(id);
                refit(id, entry);
                return Optional.of(entry.glyph);
            }
        }
        return Optional.empty();
    }

    private static String rootCause(Throwable failure) {
        Throwable cause = failure;
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }
        return cause.getClass().getSimpleName() + ": " + cause.getMessage();
    }

    /**
     * The picture an item marked with this id is drawn as, once it is ready, as a texture of exactly {@code screenSide} pixels: the size
     * it takes on the screen, so one texture pixel is one screen pixel and the screen does not resample it unevenly. An animated image
     * plays in it while it is asked for.
     *
     * @param fill whether the picture is stretched to the whole square, as the emojis of the chat's panel are; otherwise it keeps the
     *             size it has against {@link #ICON_SIDE}, so a small picture (the dot of an empty emblem place) stays small in its tile
     */
    public static Optional<Icon> icon(String id, int screenSide, boolean fill) {
        Entry entry = ENTRIES.get(id);
        if (entry == null || entry.iconSource == null) {
            return Optional.empty();
        }
        entry.iconDrawnAt = System.currentTimeMillis();
        IconKey key = new IconKey(Math.max(4, Math.min(512, screenSide)), fill);
        DynamicImage image = entry.icons.get(key);
        if (image == null) {
            image = register(Minecraft.getInstance(), "inline_art/" + id + "_icon" + key.side() + (fill ? "_fill" : ""), iconPixels(entry, key));
            entry.icons.put(key, image);
        }
        return Optional.of(new Icon(image.id(), key.side()));
    }

    /** What the picture of an item shows now, at the size and in the way of the key. */
    private static Pixels iconPixels(Entry entry, IconKey key) {
        int side = key.side();
        int drawn = key.fill() ? side : Math.max(1, Math.round(side * entry.iconFraction));
        int offset = (side - drawn) / 2;
        return scale(entry.iconFrames.isEmpty() ? entry.iconSource : entry.iconFrames.get(entry.frame), side, side, drawn, drawn, offset, offset);
    }

    /** Whether the image was asked for and could not be loaded after every attempt, so a screen waiting for it can say so. */
    public static boolean failed(String id) {
        Entry entry = ENTRIES.get(id);
        return entry != null && entry.failed;
    }

    /** The texture of an item's picture and the side of its square, in texture pixels. */
    public record Icon(Identifier texture, int side) {
    }

    /** The server said the next lines hold this image: start loading it. Anything that does not add up is ignored. */
    public static void expect(String id, String url) {
        if (!ArtLinks.isId(id) || !ArtLinks.isTrusted(url) || !ArtLinks.idOf(url).equals(id)) {
            return;
        }
        Entry entry = entry(id);
        if (entry.requested || ENTRIES.size() > MAX_IMAGES) {
            return;
        }
        entry.requested = true;
        entry.size = ArtLinks.sizeOf(url);
        entry.attempts++;
        Minecraft client = Minecraft.getInstance();
        int scale = guiScale(client);
        FETCHER.fetch(URI.create(ArtLinks.withoutSize(url)))
                .thenApplyAsync(bytes -> prepare(bytes, scale, entry.size), WORKER)
                .whenComplete((prepared, failure) -> client.execute(() -> {
                    if (failure != null) {
                        LOGGER.warn("The art {} ({}) could not be loaded (attempt {}): {}", id, url, entry.attempts,
                                rootCause(failure));
                        if (entry.attempts < MAX_ATTEMPTS) {
                            entry.requested = false;
                            CompletableFuture.delayedExecutor(RETRY_SECONDS, TimeUnit.SECONDS).execute(() -> client.execute(() -> expect(id, url)));
                        } else {
                            entry.failed = true;
                        }
                    } else if (ENTRIES.get(id) == entry) {
                        show(client, id, entry, prepared);
                    }
                }));
    }

    /** Plays the animated images that are being drawn: the next frame goes into the texture when it is due. Called every client tick. */
    public static void tick() {
        long now = System.currentTimeMillis();
        for (Entry entry : ENTRIES.values()) {
            boolean glyphDrawn = entry.dynamic != null && now - entry.drawnAt <= DRAWN_WINDOW_MS;
            boolean iconDrawn = now - entry.iconDrawnAt <= DRAWN_WINDOW_MS;
            if (entry.frames.size() < 2 || !glyphDrawn && !iconDrawn) {
                continue;
            }
            if (entry.dueAt == 0) {
                entry.dueAt = now + delayOf(entry, 0);
            } else if (now >= entry.dueAt) {
                // A pause (nothing drew the image) is not caught up on: one step, then the delay counts from now
                entry.frame = (entry.frame + 1) % entry.frames.size();
                entry.dueAt = now + delayOf(entry, entry.frame);
                if (glyphDrawn) {
                    showIn(entry.dynamic, entry.frames.get(entry.frame));
                }
                if (iconDrawn) {
                    entry.icons.forEach((key, image) -> showIn(image, iconPixels(entry, key)));
                }
            }
        }
    }

    private static int delayOf(Entry entry, int frame) {
        int delay = entry.delaysMs.get(frame);
        return delay < MIN_DELAY_MS ? DEFAULT_DELAY_MS : delay;
    }

    private static void showIn(DynamicImage image, Pixels pixels) {
        copy(pixels, image.pixels());
        image.upload();
    }

    private static void copy(Pixels pixels, NativeImage image) {
        for (int y = 0; y < pixels.height(); y++) {
            for (int x = 0; x < pixels.width(); x++) {
                image.setPixel(x, y, pixels.argb()[y * pixels.width() + x]);
            }
        }
    }

    private static void release(Minecraft client, Identifier texture) {
        DynamicImage image = IMAGES.remove(texture);
        if (image != null) {
            image.close();
        } else {
            client.getTextureManager().release(texture);
        }
    }

    /** Forgets everything, as the textures belong to the game session that is ending. */
    public static void clear() {
        Minecraft client = Minecraft.getInstance();
        ENTRIES.values().forEach(entry -> {
            if (entry.texture != null) {
                release(client, entry.texture);
            }
            entry.icons.values().forEach(icon -> release(client, icon.id()));
        });
        ENTRIES.values().forEach(entry -> entry.glyph.hide());
        ENTRIES.clear();
        animationPixels = 0;
    }

    private static Entry entry(String id) {
        return ENTRIES.computeIfAbsent(id, key -> new Entry());
    }

    private static int guiScale(Minecraft client) {
        return Math.max(1, client.getWindow().getGuiScale());
    }

    /**
     * On the worker: decode, then scale once for the glyph, from the image without its transparent margins, and once to the picture of
     * an item, which keeps them. Both keep the proportions.
     */
    private static Prepared prepare(byte[] bytes, int scale, OptionalInt size) {
        Optional<Prepared> animated = animated(bytes, scale, size);
        if (animated.isPresent()) {
            return animated.get();
        }
        try {
            BufferedImage source = ImageDecoder.decode(bytes);
            BufferedImage original = nativePixels(source);
            BufferedImage trimmed = trim(original);
            return new Prepared(glyphPixels(trimmed, scale, size), iconSource(source, original, ICON_SIDE), iconFraction(source, original),
                    trimmed, scale, List.of(), List.of(), List.of());
        } catch (ImageDecoder.DecodeException e) {
            throw new IllegalStateException(e.failure().name(), e);
        }
    }

    /**
     * On the worker: the frames of a GIF with more than one, each scaled for the glyph as a whole canvas so they stay aligned. Empty for
     * anything else, which is then read as a still image (the first frame of a GIF that cannot be read as an animation).
     */
    private static Optional<Prepared> animated(byte[] bytes, int scale, OptionalInt size) {
        if (bytes.length < 3 || bytes[0] != 'G' || bytes[1] != 'I' || bytes[2] != 'F') {
            return Optional.empty();
        }
        List<Pixels> frames = new ArrayList<>();
        List<BufferedImage> iconFrames = new ArrayList<>();
        List<Integer> delays = new ArrayList<>();
        float[] fraction = new float[1];
        try {
            GifDecoder.frames(bytes, MAX_ANIMATION_FRAMES, (canvas, delay) -> {
                frames.add(glyphPixels(canvas, scale, size));
                fraction[0] = iconFraction(canvas, canvas);
                // Never read as enlarged art: frames of one animation could then be told apart and come out at different sizes
                iconFrames.add(iconSource(canvas, canvas, MAX_ICON_FRAME_SIDE));
                delays.add(delay);
            });
        } catch (ImageDecoder.DecodeException e) {
            return Optional.empty();
        }
        if (frames.size() < 2) {
            return Optional.empty();
        }
        return Optional.of(new Prepared(frames.get(0), iconFrames.get(0), fraction[0], null, scale, List.copyOf(frames), List.copyOf(iconFrames), List.copyOf(delays)));
    }

    /**
     * The picture of an item, a square the image is fitted into. Art with a native pixel grid keeps that grid, centered and not resampled:
     * the texture is sampled without blending, so a screen that draws it at a whole multiple of its size (32 pixels at an even GUI scale)
     * shows every pixel of the art as a square of equal size. Any other picture is shrunk to at most {@code maxSide} pixels; the square
     * is never larger than the picture, which would leave a small one (an emoji of 64 pixels) lost in the middle of it.
     */
    private static BufferedImage iconSource(BufferedImage source, BufferedImage original, int maxSide) {
        int longest = Math.max(original.getWidth(), original.getHeight());
        int side = original == source ? Math.min(maxSide, longest) : longest;
        int width = Math.max(1, Math.round(original.getWidth() * (float) side / longest));
        int height = Math.max(1, Math.round(original.getHeight() * (float) side / longest));
        Pixels pixels = scale(original, side, side, width, height, (side - width) / 2, (side - height) / 2);
        BufferedImage square = new BufferedImage(side, side, BufferedImage.TYPE_INT_ARGB);
        square.setRGB(0, 0, side, side, pixels.argb(), 0, side);
        return square;
    }

    /**
     * How much of a tile an item's picture takes when it is not stretched: art with a native pixel grid fills it, any other picture takes
     * its own size against {@link #ICON_SIDE}, as an emblem of 128 pixels or more fills its tile and a smaller one is drawn smaller.
     */
    private static float iconFraction(BufferedImage source, BufferedImage original) {
        return original != source ? 1.0F : Math.min(1.0F, Math.max(source.getWidth(), source.getHeight()) / (float) ICON_SIDE);
    }

    /** The glyph's pixels: as tall as it is drawn on screen, so one texture pixel is one screen pixel at this GUI scale. */
    private static Pixels glyphPixels(BufferedImage trimmed, int scale, OptionalInt size) {
        boolean wide = trimmed.getWidth() >= WIDE_RATIO * trimmed.getHeight();
        int height = size.orElse(wide ? WIDE_HEIGHT : HEIGHT) * scale;
        int width = Math.max(1, Math.min(MAX_WIDTH * scale, Math.round(trimmed.getWidth() * (float) height / trimmed.getHeight())));
        return scale(trimmed, width, height, width, height, 0, 0);
    }

    /** The image cut to the box that holds everything visible; the image itself when nothing is, or nothing can be cut. */
    private static BufferedImage trim(BufferedImage source) {
        int minX = source.getWidth();
        int minY = source.getHeight();
        int maxX = -1;
        int maxY = -1;
        for (int y = 0; y < source.getHeight(); y++) {
            for (int x = 0; x < source.getWidth(); x++) {
                if ((source.getRGB(x, y) >>> 24) >= MARGIN_ALPHA) {
                    minX = Math.min(minX, x);
                    maxX = Math.max(maxX, x);
                    minY = Math.min(minY, y);
                    maxY = Math.max(maxY, y);
                }
            }
        }
        if (maxX < 0 || (minX == 0 && minY == 0 && maxX == source.getWidth() - 1 && maxY == source.getHeight() - 1)) {
            return source;
        }
        BufferedImage cut = new BufferedImage(maxX - minX + 1, maxY - minY + 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D canvas = cut.createGraphics();
        try {
            canvas.drawImage(source, -minX, -minY, null);
        } finally {
            canvas.dispose();
        }
        return cut;
    }

    /** The GUI scale changed since the glyph's texture was made: make it again for the new one, so it stays one pixel to one pixel. */
    private static void refit(String id, Entry entry) {
        Minecraft client = Minecraft.getInstance();
        int scale = guiScale(client);
        if (entry.trimmed == null || entry.rebuilding || entry.scale == scale) {
            return;
        }
        entry.rebuilding = true;
        BufferedImage trimmed = entry.trimmed;
        CompletableFuture.supplyAsync(() -> glyphPixels(trimmed, scale, entry.size), WORKER).whenComplete((pixels, failure) -> client.execute(() -> {
            entry.rebuilding = false;
            if (failure == null && ENTRIES.get(id) == entry) {
                showGlyph(client, id, entry, pixels, scale);
            }
        }));
    }

    /** The image drawn at the size given, at that place of a canvas that is transparent around it. */
    private static Pixels scale(BufferedImage source, int width, int height, int drawnWidth, int drawnHeight, int x, int y) {
        int sourceWidth = source.getWidth();
        int sourceHeight = source.getHeight();
        int[] from = source.getRGB(0, 0, sourceWidth, sourceHeight, null, 0, sourceWidth);
        int[] out = new int[width * height];
        for (int dy = 0; dy < drawnHeight; dy++) {
            double top = dy * (double) sourceHeight / drawnHeight;
            double bottom = (dy + 1) * (double) sourceHeight / drawnHeight;
            for (int dx = 0; dx < drawnWidth; dx++) {
                double left = dx * (double) sourceWidth / drawnWidth;
                double right = (dx + 1) * (double) sourceWidth / drawnWidth;
                out[(y + dy) * width + x + dx] = average(from, sourceWidth, sourceHeight, left, right, top, bottom);
            }
        }
        return new Pixels(width, height, out);
    }

    /**
     * The mean of the source pixels under one box, weighted by how much of each the box covers and by their opacity. A plain mean of the
     * colors would pull the color of transparent pixels into the edges, a dark fringe around the art.
     */
    private static int average(int[] pixels, int width, int height, double left, double right, double top, double bottom) {
        double alpha = 0;
        double red = 0;
        double green = 0;
        double blue = 0;
        double area = 0;
        for (int sy = (int) Math.floor(top); sy < Math.min(height, Math.ceil(bottom)); sy++) {
            double rowWeight = Math.min(bottom, sy + 1) - Math.max(top, sy);
            for (int sx = (int) Math.floor(left); sx < Math.min(width, Math.ceil(right)); sx++) {
                double weight = rowWeight * (Math.min(right, sx + 1) - Math.max(left, sx));
                int argb = pixels[sy * width + sx];
                double opacity = (argb >>> 24) * weight;
                alpha += opacity;
                red += ((argb >> 16) & 0xFF) * opacity;
                green += ((argb >> 8) & 0xFF) * opacity;
                blue += (argb & 0xFF) * opacity;
                area += weight;
            }
        }
        if (alpha <= 0 || area <= 0) {
            return 0;
        }
        return (Math.round((float) (alpha / area)) << 24) | (Math.round((float) (red / alpha)) << 16)
                | (Math.round((float) (green / alpha)) << 8) | Math.round((float) (blue / alpha));
    }

    /**
     * The art as it was drawn, when the picture is a hand-made small image enlarged by whole pixels (a 32 pixel icon exported at 128):
     * one pixel per block, so shrinking it works from the real pixels and not from their blurred enlargement. Any other picture is
     * returned as it is.
     */
    private static BufferedImage nativePixels(BufferedImage source) {
        int width = source.getWidth();
        int height = source.getHeight();
        int[] pixels = source.getRGB(0, 0, width, height, null, 0, width);
        for (int block = 8; block >= 2; block--) {
            if (width % block == 0 && height % block == 0 && isEnlargedBy(pixels, width, height, block)) {
                BufferedImage small = new BufferedImage(width / block, height / block, BufferedImage.TYPE_INT_ARGB);
                for (int y = 0; y < small.getHeight(); y++) {
                    for (int x = 0; x < small.getWidth(); x++) {
                        small.setRGB(x, y, pixels[y * block * width + x * block]);
                    }
                }
                return small;
            }
        }
        return source;
    }

    private static boolean isEnlargedBy(int[] pixels, int width, int height, int block) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int corner = pixels[(y - y % block) * width + (x - x % block)];
                int here = pixels[y * width + x];
                if (here != corner && !((here >>> 24) == 0 && (corner >>> 24) == 0)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static DynamicImage register(Minecraft client, String path, Pixels pixels) {
        NativeImage image = new NativeImage(pixels.width(), pixels.height(), true);
        copy(pixels, image);
        Identifier texture = Identifier.fromNamespaceAndPath(NetworkProtocol.NAMESPACE, path);
        DynamicImage made = ClientCompat.get().dynamicImage(client, texture, "enriquecraft inline art", image);
        IMAGES.put(texture, made);
        return made;
    }

    /** On the client thread: the textures are made here, and the glyph starts drawing its. */
    private static void show(Minecraft client, String id, Entry entry, Prepared prepared) {
        entry.trimmed = prepared.trimmed();
        entry.iconSource = prepared.icon();
        entry.iconFraction = prepared.iconFraction();
        showGlyph(client, id, entry, prepared.glyph(), prepared.scale());
        // Past the limit the image stays on its first frame
        long pixels = prepared.animationPixels();
        if (prepared.frames().size() > 1 && animationPixels + pixels <= MAX_ANIMATION_PIXELS) {
            animationPixels += pixels;
            entry.frames = prepared.frames();
            entry.iconFrames = prepared.iconFrames();
            entry.delaysMs = prepared.delaysMs();
            entry.frame = 0;
            entry.dueAt = 0;
        }
    }

    private static void showGlyph(Minecraft client, String id, Entry entry, Pixels pixels, int scale) {
        if (entry.texture != null) {
            release(client, entry.texture);
        }
        entry.scale = scale;
        entry.dynamic = register(client, "inline_art/" + id + "_x" + scale, pixels);
        entry.texture = entry.dynamic.id();
        entry.glyph.show(entry.texture, pixels.width() / (float) scale, pixels.height() / (float) scale);
        generation++;
        // The lines that hold the glyph were laid out before it had its width
        client.gui.hud.getChat().rescaleChat();
    }
}
