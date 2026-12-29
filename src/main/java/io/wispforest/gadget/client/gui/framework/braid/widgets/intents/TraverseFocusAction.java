package io.wispforest.gadget.client.gui.framework.braid.widgets.intents;

import io.wispforest.gadget.client.gui.framework.braid.framework.BuildContext;
import io.wispforest.gadget.client.gui.framework.braid.widgets.focus.Focusable;
import io.wispforest.gadget.client.gui.framework.braid.widgets.intents.Action;

public class TraverseFocusAction extends Action<TraverseFocusIntent> {
    @Override
    public void invoke(BuildContext context, TraverseFocusIntent intent) {
        Focusable.of(context).traverseFocus(intent.direction());
    }
}
