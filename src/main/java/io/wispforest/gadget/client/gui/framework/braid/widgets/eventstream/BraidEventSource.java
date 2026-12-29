package io.wispforest.gadget.client.gui.framework.braid.widgets.eventstream;

import io.wispforest.gadget.client.gui.framework.util.EventSource;
import io.wispforest.gadget.client.gui.framework.util.EventStream;

public class BraidEventSource<T> extends EventSource<BraidEventStream.Listener<T>> {
    BraidEventSource(EventStream<BraidEventStream.Listener<T>> stream) {
        super(stream);
    }
}
