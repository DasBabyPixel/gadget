package io.wispforest.gadget.mixin.client.gui.framework;

import io.wispforest.gadget.client.gui.framework.ui.util.MatrixStackTransformer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsMixin implements MatrixStackTransformer {
    @Shadow
    public abstract Matrix3x2fStack pose();

    @Override
    public Matrix3x2fStack gadget$getMatrixStack() {
        return this.pose();
    }
}
