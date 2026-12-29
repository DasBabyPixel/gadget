package io.wispforest.gadget.client.gui.framework.braid.framework.widget;

import io.wispforest.gadget.client.gui.framework.braid.framework.instance.LeafWidgetInstance;
import io.wispforest.gadget.client.gui.framework.braid.framework.proxy.LeafInstanceWidgetProxy;
import io.wispforest.gadget.client.gui.framework.braid.framework.proxy.WidgetProxy;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.InstanceWidget;

public abstract class LeafInstanceWidget extends InstanceWidget {

    @Override
    public abstract LeafWidgetInstance<?> instantiate();

    @Override
    public WidgetProxy proxy() {
        return new LeafInstanceWidgetProxy(this);
    }
}
