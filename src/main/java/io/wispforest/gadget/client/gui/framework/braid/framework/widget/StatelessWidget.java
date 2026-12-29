package io.wispforest.gadget.client.gui.framework.braid.framework.widget;

import io.wispforest.gadget.client.gui.framework.braid.framework.BuildContext;
import io.wispforest.gadget.client.gui.framework.braid.framework.proxy.StatelessProxy;
import io.wispforest.gadget.client.gui.framework.braid.framework.proxy.WidgetProxy;

public abstract class StatelessWidget extends Widget {

    public abstract Widget build(BuildContext context);

    @Override
    public WidgetProxy proxy() {
        return new StatelessProxy(this);
    }
}
