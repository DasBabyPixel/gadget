package io.wispforest.gadget.client.gui.framework.braid.widgets.slider;

import io.wispforest.gadget.client.gui.framework.braid.framework.BuildContext;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.StatelessWidget;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.Widget;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.EmptyWidget;
import io.wispforest.gadget.client.gui.framework.braid.widgets.button.ButtonPanel;

public class DefaultSliderHandle extends StatelessWidget {

    public final boolean active;

    public DefaultSliderHandle(boolean active) {
        this.active = active;
    }

    @Override
    public Widget build(BuildContext context) {
        return new ButtonPanel(
            this.active,
            EmptyWidget.INSTANCE
        );
    }
}
