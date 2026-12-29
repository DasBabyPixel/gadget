package io.wispforest.gadget.client.gui.framework.braid.core.events;

import io.wispforest.gadget.client.gui.framework.braid.core.KeyModifiers;

public record CharInputEvent(char codepoint, KeyModifiers modifiers) implements UserEvent {
    public CharInputEvent(char codepoint, int modifiers) {
        this(codepoint, new KeyModifiers(modifiers));
    }
}
