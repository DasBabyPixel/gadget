package io.wispforest.gadget.client.gui.framework.braid.framework.instance;

import io.wispforest.gadget.client.gui.framework.braid.framework.instance.WidgetInstance;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.InstanceWidget;

public abstract class LeafWidgetInstance<T extends InstanceWidget> extends WidgetInstance<T> {

    public LeafWidgetInstance(T widget) {
        super(widget);
    }

    @Override
    public void visitChildren(Visitor visitor) {}
}
