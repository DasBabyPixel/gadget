package io.wispforest.gadget.client.gui.framework.braid.widgets.overlay;

import io.wispforest.gadget.client.gui.framework.braid.framework.widget.InheritedWidget;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.Widget;

class OverlayProvider extends InheritedWidget {

    public final Overlay.State state;

    protected OverlayProvider(Overlay.State state, Widget child) {
        super(child);
        this.state = state;
    }

    @Override
    public boolean mustRebuildDependents(InheritedWidget newWidget) {
        return false;
    }
}
