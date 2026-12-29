package io.wispforest.gadget.client.gui.framework.ui.event;

import io.wispforest.gadget.client.gui.framework.util.EventStream;

public interface MouseEnter {
    void onMouseEnter();

    static EventStream<MouseEnter> newStream() {
        return new EventStream<>(subscribers -> () -> {
            for (var subscriber : subscribers) {
                subscriber.onMouseEnter();
            }
        });
    }
}
