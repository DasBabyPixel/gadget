package io.wispforest.gadget.client.gui.framework.braid.widgets.basic;

import io.wispforest.gadget.client.gui.framework.braid.core.Insets;
import io.wispforest.gadget.client.gui.framework.braid.framework.BuildContext;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.StatelessWidget;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.Widget;

public class EmptyWidget extends StatelessWidget {

    public static final EmptyWidget INSTANCE = new EmptyWidget();

    private EmptyWidget() {}

    @Override
    public Widget build(BuildContext context) {
        return new Padding(Insets.none());
    }
}
