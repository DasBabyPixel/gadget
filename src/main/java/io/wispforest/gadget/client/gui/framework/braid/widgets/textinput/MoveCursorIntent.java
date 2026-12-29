package io.wispforest.gadget.client.gui.framework.braid.widgets.textinput;

import io.wispforest.gadget.client.gui.framework.braid.widgets.intents.Intent;

public record MoveCursorIntent(Direction direction, boolean skipWord, boolean selecting) implements Intent {
    public enum Direction {
        UP, DOWN, LEFT, RIGHT
    }
}
