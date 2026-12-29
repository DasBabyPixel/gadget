package io.wispforest.gadget.client.gui.framework.ui.core;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.ApiStatus;

/**
 * Represents a two-dimensional value, used for
 * describing position-less rectangles in 2D-space
 *
 * @param width  The width of the rectangle
 * @param height The height of the rectangle
 */
public record Size(int width, int height) {

    public static final MapCodec<Size> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.INT.fieldOf("width").forGetter(Size::width),
            Codec.INT.fieldOf("height").forGetter(Size::height)
    ).apply(i, Size::new));
    public static final Codec<Size> CODEC = MAP_CODEC.codec();

    private static final Size ZERO = new Size(0, 0);

    @ApiStatus.Internal
    @Deprecated(forRemoval = true)
    public Size {}

    public static Size of(int width, int height) {
        return new Size(width, height);
    }

    public static Size square(int sideLength) {
        return new Size(sideLength, sideLength);
    }

    /**
     * @return A size with both values equal to 0
     */
    public static Size zero() {
        return ZERO;
    }
}
