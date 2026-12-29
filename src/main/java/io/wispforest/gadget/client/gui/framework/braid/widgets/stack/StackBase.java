package io.wispforest.gadget.client.gui.framework.braid.widgets.stack;

import io.wispforest.gadget.client.gui.framework.braid.framework.widget.Widget;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.VisitorWidget;
import io.wispforest.gadget.client.gui.framework.braid.widgets.stack.StackParentData;

public class StackBase extends VisitorWidget {

    public StackBase(Widget child) {
        super(child);
    }

    private static final Visitor<StackBase> VISITOR = (widget, instance) -> {
        if (instance.parentData != StackParentData.INSTANCE) {
            instance.parentData = StackParentData.INSTANCE;
            instance.markNeedsLayout();
        }
    };

    @Override
    public Proxy<?> proxy() {
        return new Proxy<>(this, VISITOR);
    }
}
