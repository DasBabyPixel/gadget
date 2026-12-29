package io.wispforest.gadget.client.gui.framework.braid.framework.widget;

import io.wispforest.gadget.client.gui.framework.braid.framework.instance.OptionalChildWidgetInstance;
import io.wispforest.gadget.client.gui.framework.braid.framework.proxy.OptionalChildInstanceWidgetProxy;
import io.wispforest.gadget.client.gui.framework.braid.framework.proxy.WidgetProxy;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.InstanceWidget;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.Widget;
import org.jetbrains.annotations.Nullable;

public abstract class OptionalChildInstanceWidget extends InstanceWidget {
    public final @Nullable Widget child;

    public OptionalChildInstanceWidget(@Nullable Widget child) {
        this.child = child;
    }

    @Override
    public abstract OptionalChildWidgetInstance<?> instantiate();

    @Override
    public WidgetProxy proxy() {
        return new OptionalChildInstanceWidgetProxy(this);
    }
}
