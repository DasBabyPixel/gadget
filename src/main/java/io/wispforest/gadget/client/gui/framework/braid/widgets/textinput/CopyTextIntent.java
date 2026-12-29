package io.wispforest.gadget.client.gui.framework.braid.widgets.textinput;

import io.wispforest.gadget.client.gui.framework.braid.widgets.intents.Intent;

public record CopyTextIntent(boolean delete) implements Intent {}
