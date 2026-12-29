package io.wispforest.gadget.client.gui.framework.braid.framework.widget;

import io.wispforest.gadget.client.gui.framework.braid.framework.instance.WidgetInstance;

public abstract class InstanceWidget extends Widget {
    public abstract WidgetInstance<?> instantiate();
}
