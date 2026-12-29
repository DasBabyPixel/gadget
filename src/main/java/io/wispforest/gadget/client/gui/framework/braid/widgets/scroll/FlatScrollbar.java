package io.wispforest.gadget.client.gui.framework.braid.widgets.scroll;

import io.wispforest.gadget.client.gui.framework.braid.core.Color;
import io.wispforest.gadget.client.gui.framework.braid.core.Insets;
import io.wispforest.gadget.client.gui.framework.braid.core.LayoutAxis;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Box;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.HoverableBuilder;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Padding;

public class FlatScrollbar extends Scrollbar {
    public FlatScrollbar(LayoutAxis axis, ScrollController controller, Color color, Color hoveredColor) {
        super(
            axis,
            controller,
            new Padding(Insets.none()),
            new HoverableBuilder(
                new Box(color),
                new Box(hoveredColor)
            )
        );
    }
}
