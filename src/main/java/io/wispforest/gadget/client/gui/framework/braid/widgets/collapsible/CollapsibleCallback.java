package io.wispforest.gadget.client.gui.framework.braid.widgets.collapsible;

@FunctionalInterface
public interface CollapsibleCallback {
    void onToggled(boolean nowCollapsed);
}
