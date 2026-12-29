package io.wispforest.gadget.client.gui.framework.braid.widgets.textinput;

import io.wispforest.gadget.client.gui.framework.braid.widgets.intents.Intent;

public record TeleportCursorIntent(boolean toStart, boolean selecting) implements Intent {}
