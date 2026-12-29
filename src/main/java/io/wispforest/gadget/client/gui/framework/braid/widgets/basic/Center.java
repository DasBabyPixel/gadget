package io.wispforest.gadget.client.gui.framework.braid.widgets.basic;

import io.wispforest.gadget.client.gui.framework.braid.core.Alignment;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.Widget;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Align;
import org.jetbrains.annotations.Nullable;

public class Center extends Align {
    public Center(@Nullable Double widthFactor, @Nullable Double heightFactor, Widget child) {
        super(Alignment.CENTER, widthFactor, heightFactor, child);
    }

    public Center(Widget child) {
        this(null, null, child);
    }
}
