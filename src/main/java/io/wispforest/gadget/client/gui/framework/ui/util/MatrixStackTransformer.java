package io.wispforest.gadget.client.gui.framework.ui.util;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;

/**
 * Helper interface implemented on top of the {@link GuiGraphicsExtractor} to allow for easier matrix stack transformations
 */
public interface MatrixStackTransformer {

    default MatrixStackTransformer translate(double x, double y) {
        this.gadget$getMatrixStack().translate((float) x, (float) y);
        return this;
    }

    default MatrixStackTransformer translate(float x, float y) {
        this.gadget$getMatrixStack().translate(x, y);
        return this;
    }

    default MatrixStackTransformer scale(float x, float y) {
        this.gadget$getMatrixStack().scale(x, y);
        return this;
    }

    default MatrixStackTransformer push() {
        this.gadget$getMatrixStack().pushMatrix();
        return this;
    }

    default MatrixStackTransformer pop() {
        this.gadget$getMatrixStack().popMatrix();
        return this;
    }

    default MatrixStackTransformer mul(Matrix3x2f matrix) {
        this.gadget$getMatrixStack().mul(matrix);
        return this;
    }

    default Matrix3x2fStack gadget$getMatrixStack() {
        throw new IllegalStateException("getMatrices() method hasn't been override leading to exception!");
    }
}
