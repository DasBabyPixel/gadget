package io.wispforest.gadget.client.gui.framework.braid.widgets.scroll;

import io.wispforest.gadget.client.gui.framework.braid.core.LayoutAxis;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Panel;
import io.wispforest.gadget.client.gui.framework.ui.component.ButtonComponent;

public class ButtonScrollbar extends Scrollbar {

    public ButtonScrollbar(LayoutAxis axis, ScrollController controller) {
        super(
            axis,
            controller,
            new Panel(ButtonComponent.DISABLED_TEXTURE),
            new Panel(ButtonComponent.ACTIVE_TEXTURE)
        );
    }

}
