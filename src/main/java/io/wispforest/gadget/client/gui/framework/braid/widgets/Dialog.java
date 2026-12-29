package io.wispforest.gadget.client.gui.framework.braid.widgets;

import io.wispforest.gadget.client.gui.framework.braid.core.Color;
import io.wispforest.gadget.client.gui.framework.braid.framework.BuildContext;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.StatelessWidget;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.Widget;
import io.wispforest.gadget.client.gui.framework.braid.widgets.Navigator;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Box;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Center;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.HitTestTrap;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.MouseArea;
import org.lwjgl.glfw.GLFW;

public class Dialog extends StatelessWidget {

    public final Color barrierColor;
    public final boolean barrierCanDismiss;
    public final Widget child;

    public Dialog(Color barrierColor, boolean barrierCanDismiss, Widget child) {
        this.barrierColor = barrierColor;
        this.barrierCanDismiss = barrierCanDismiss;
        this.child = child;
    }

    public Dialog(Color barrierColor, Widget child) {
        this(barrierColor, true, child);
    }

    public Dialog(boolean barrierCanDismiss, Widget child) {
        this(DEFAULT_BARRIER_COLOR, barrierCanDismiss, child);
    }

    public Dialog(Widget child) {
        this(DEFAULT_BARRIER_COLOR, true, child);
    }

    @Override
    public Widget build(BuildContext context) {
        return new HitTestTrap(
            new MouseArea(
                widget -> widget
                    .clickCallback((x, y, button, modifiers) -> {
                        if (!this.barrierCanDismiss || button != GLFW.GLFW_MOUSE_BUTTON_LEFT) return false;

                        Navigator.pop(context);
                        return true;
                    }),
                new Box(
                    this.barrierColor,
                    new Center(
                        new HitTestTrap(
                            this.child
                        )
                    )
                )
            )
        );
    }

    // ---

    private static final Color DEFAULT_BARRIER_COLOR = Color.BLACK.withA(.25);
}