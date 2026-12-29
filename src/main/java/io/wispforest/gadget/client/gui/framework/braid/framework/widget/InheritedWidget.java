package io.wispforest.gadget.client.gui.framework.braid.framework.widget;

import io.wispforest.gadget.client.gui.framework.braid.framework.proxy.InheritedProxy;
import io.wispforest.gadget.client.gui.framework.braid.framework.proxy.WidgetProxy;

public abstract class InheritedWidget extends Widget {
    public final Widget child;

    protected InheritedWidget(Widget child) {
        this.child = child;
    }

    @Override
    public WidgetProxy proxy() {
        return new InheritedProxy(this);
    }

    // ---

    public Object inheritedKey() {
        return this.getClass();
    }

    public abstract boolean mustRebuildDependents(InheritedWidget newWidget);
}
