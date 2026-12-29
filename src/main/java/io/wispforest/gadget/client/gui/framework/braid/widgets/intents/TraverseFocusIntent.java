package io.wispforest.gadget.client.gui.framework.braid.widgets.intents;

import io.wispforest.gadget.client.gui.framework.braid.widgets.focus.FocusTraversalDirection;
import io.wispforest.gadget.client.gui.framework.braid.widgets.intents.Intent;

public record TraverseFocusIntent(FocusTraversalDirection direction) implements Intent {}
