package io.wispforest.gadget.client.gui.framework.braid.widgets.basic;

import io.wispforest.gadget.client.gui.framework.braid.core.BraidGraphics;
import io.wispforest.gadget.client.gui.framework.braid.framework.instance.SingleChildWidgetInstance;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.SingleChildInstanceWidget;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.Widget;
import io.wispforest.gadget.client.gui.framework.ui.renderstate.BlurQuadElementRenderState;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Matrix3x2f;

public class Blur extends SingleChildInstanceWidget {

    public final float quality;
    public final float size;
    public final boolean blurChild;

    public Blur(float quality, float size, boolean blurChild, Widget child) {
        super(child);
        this.quality = quality;
        this.size = size;
        this.blurChild = blurChild;
    }

    @Override
    public SingleChildWidgetInstance<Blur> instantiate() {
        return new Instance(this);
    }

    public static class Instance extends SingleChildWidgetInstance.ShrinkWrap<Blur> {

        public Instance(Blur widget) {
            super(widget);
        }

        @Override
        public void draw(BraidGraphics graphics) {
            if (!this.widget.blurChild) {
                this.drawBlur(graphics);
            }

            super.draw(graphics);

            if (this.widget.blurChild) {
                this.drawBlur(graphics);
            }
        }

        private void drawBlur(BraidGraphics ctx) {
            ctx.guiRenderState.addGuiElement(new BlurQuadElementRenderState(
                new Matrix3x2f(ctx.pose()),
                new ScreenRectangle(0, 0, (int) this.transform.width(), (int) this.transform.height()),
                ctx.scissorStack.peek(),
                16, this.widget.quality, this.widget.size
            ));
        }
    }
}
