package io.wispforest.gadget.client.gui.framework.braid.framework.widget;

import io.wispforest.gadget.client.gui.framework.braid.framework.instance.SingleChildWidgetInstance;
import io.wispforest.gadget.client.gui.framework.braid.framework.proxy.SingleChildInstanceWidgetProxy;
import io.wispforest.gadget.client.gui.framework.braid.framework.proxy.WidgetProxy;

public abstract class SingleChildInstanceWidget extends InstanceWidget {

    public final Widget child;

    protected SingleChildInstanceWidget(Widget child) {
        this.child = child;
    }

    @Override
    public abstract SingleChildWidgetInstance<?> instantiate();

    @Override
    public WidgetProxy proxy() {
        return new SingleChildInstanceWidgetProxy(this);
    }
}
