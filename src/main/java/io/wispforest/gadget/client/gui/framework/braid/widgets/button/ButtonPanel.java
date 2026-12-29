package io.wispforest.gadget.client.gui.framework.braid.widgets.button;

import io.wispforest.gadget.client.gui.framework.braid.framework.BuildContext;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.StatelessWidget;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.Widget;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.HoverableBuilder;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Panel;
import io.wispforest.gadget.client.gui.framework.braid.widgets.focus.Focusable;
import io.wispforest.gadget.client.gui.framework.ui.component.ButtonComponent;

public class ButtonPanel extends StatelessWidget {
    public final boolean active;
    public final Widget child;

    public ButtonPanel(boolean active, Widget child) {
        this.active = active;
        this.child = child;
    }

    @Override
    public Widget build(BuildContext context) {
        return new HoverableBuilder(
            (innerContext, hovered, child) -> {
                return new Panel(
                    this.active
                        ? (hovered || Focusable.shouldShowHighlight(context))
                        ? ButtonComponent.HOVERED_TEXTURE
                        : ButtonComponent.ACTIVE_TEXTURE
                        : ButtonComponent.DISABLED_TEXTURE,
                    child
                );
            },
            this.child
        );
    }
}
