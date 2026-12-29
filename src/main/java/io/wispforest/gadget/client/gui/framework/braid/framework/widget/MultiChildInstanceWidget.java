package io.wispforest.gadget.client.gui.framework.braid.framework.widget;

import io.wispforest.gadget.client.gui.framework.braid.framework.instance.MultiChildWidgetInstance;
import io.wispforest.gadget.client.gui.framework.braid.framework.proxy.MultiChildInstanceWidgetProxy;
import io.wispforest.gadget.client.gui.framework.braid.framework.proxy.WidgetProxy;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.InstanceWidget;

import java.util.List;

public abstract class MultiChildInstanceWidget extends InstanceWidget {
    public final List<? extends Widget> children;

    protected MultiChildInstanceWidget(List<? extends Widget> children) {
        this.children = children;
    }

    @Override
    public abstract MultiChildWidgetInstance<?> instantiate();

    @Override
    public WidgetProxy proxy() {
        return new MultiChildInstanceWidgetProxy(this);
    }
}
