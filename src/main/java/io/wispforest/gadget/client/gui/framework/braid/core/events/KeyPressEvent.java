package io.wispforest.gadget.client.gui.framework.braid.core.events;

import io.wispforest.gadget.client.gui.framework.braid.core.KeyModifiers;

public record KeyPressEvent(int keyCode, int scancode, KeyModifiers modifiers) implements UserEvent {
    public KeyPressEvent(int keyCode, int scancode, int modifiers) {
        this(keyCode, scancode, new KeyModifiers(modifiers));
    }
}
