package io.wispforest.gadget.mixin.client.gui.framework.ui.access;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Mixin(GuiGraphicsExtractor.class)
public interface GuiGraphicsExtractorAccessor {
    @Invoker("tooltip")
    void owo$tooltip(final Font font, final List<ClientTooltipComponent> lines, final int xo, final int yo, final ClientTooltipPositioner positioner, final @Nullable Identifier style, boolean extraSpaceAfterFirstLine);

    @Accessor("pose")
    Matrix3x2fStack owo$getPose();

    @Mutable
    @Accessor("pose")
    void owo$setPose(Matrix3x2fStack matrices);

    @Accessor("scissorStack")
    GuiGraphicsExtractor.ScissorStack owo$getScissorStack();

    @Mutable
    @Accessor("scissorStack")
    void owo$setScissorStack(GuiGraphicsExtractor.ScissorStack scissorStack);

    @Accessor("deferredTooltip")
    void owo$setDeferredTooltip(Runnable drawer);

    @Accessor("deferredTooltip")
    Runnable owo$getDeferredTooltip();

    @Accessor("mouseX")
    int owo$getMouseX();

    @Accessor("mouseY")
    int owo$getMouseY();
}
