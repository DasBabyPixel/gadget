package io.wispforest.gadget.client.gui.framework.ui.event;

import io.wispforest.gadget.client.gui.framework.ui.core.UIComponent;
import io.wispforest.gadget.client.gui.framework.util.EventStream;

public interface FocusGained {
    void onFocusGained(UIComponent.FocusSource source);

    static EventStream<FocusGained> newStream() {
        return new EventStream<>(subscribers -> source -> {
            for (var subscriber : subscribers) {
                subscriber.onFocusGained(source);
            }
        });
    }
}
