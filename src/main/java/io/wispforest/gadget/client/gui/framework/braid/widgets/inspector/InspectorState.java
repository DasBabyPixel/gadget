package io.wispforest.gadget.client.gui.framework.braid.widgets.inspector;

import io.wispforest.gadget.client.gui.framework.braid.widgets.eventstream.BraidEventSource;
import io.wispforest.gadget.client.gui.framework.braid.widgets.inspector.RevealEvent;
import io.wispforest.gadget.client.gui.framework.braid.widgets.sharedstate.ShareableState;
import org.jetbrains.annotations.Nullable;

public class InspectorState extends ShareableState {
    public @Nullable Object selectedElement;
    public @Nullable RevealEvent lastRevealEvent;
    public @Nullable BraidEventSource<RevealEvent> revealSource;
}
