package io.wispforest.gadget.client.gui.framework.ui.renderstate;

import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.jetbrains.annotations.Nullable;

public record CubeMapElementRenderState(
    CubeMap cubeMap,
    boolean rotate,
    ScreenRectangle bounds,
    ScreenRectangle scissorArea
) implements PictureInPictureRenderState {

    public static OutputOverride outputOverride = null;

    @Override
    public int x0() {
        return this.bounds.left();
    }

    @Override
    public int x1() {
        return this.bounds.right();
    }

    @Override
    public int y0() {
        return this.bounds.top();
    }

    @Override
    public int y1() {
        return this.bounds.bottom();
    }

    @Override
    public float scale() {
        return 1;
    }

    @Override
    public @Nullable ScreenRectangle scissorArea() {
        return this.scissorArea;
    }

    @Override
    public @Nullable ScreenRectangle bounds() {
        return this.scissorArea != null ? this.scissorArea.intersection(this.bounds) : this.bounds;
    }

    public record OutputOverride(GpuTextureView color, GpuTextureView depth, int resetColor) {}
}
