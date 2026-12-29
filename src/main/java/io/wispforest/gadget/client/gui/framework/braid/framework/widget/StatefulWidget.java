package io.wispforest.gadget.client.gui.framework.braid.framework.widget;

import io.wispforest.gadget.client.gui.framework.braid.framework.proxy.StatefulProxy;
import io.wispforest.gadget.client.gui.framework.braid.framework.proxy.WidgetProxy;
import io.wispforest.gadget.client.gui.framework.braid.framework.proxy.WidgetState;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.Widget;

public abstract class StatefulWidget extends Widget {
    public abstract WidgetState<?> createState();

    @Override
    public WidgetProxy proxy() {
        return new StatefulProxy(this);
    }
}
