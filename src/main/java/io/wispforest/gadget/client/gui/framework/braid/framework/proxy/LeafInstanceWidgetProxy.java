package io.wispforest.gadget.client.gui.framework.braid.framework.proxy;

import com.google.common.base.Preconditions;
import io.wispforest.gadget.client.gui.framework.braid.framework.instance.WidgetInstance;
import io.wispforest.gadget.client.gui.framework.braid.framework.proxy.InstanceWidgetProxy;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.LeafInstanceWidget;
import org.jetbrains.annotations.Nullable;

public class LeafInstanceWidgetProxy extends InstanceWidgetProxy {
    public LeafInstanceWidgetProxy(LeafInstanceWidget widget) {
        super(widget);
    }

    @Override
    public void visitChildren(Visitor visitor) {}

    @Override
    public void notifyDescendantInstance(@Nullable WidgetInstance<?> instance, @Nullable Object slot) {
        Preconditions.checkState(false, "a leaf proxy cannot have descendant instances");
    }
}
