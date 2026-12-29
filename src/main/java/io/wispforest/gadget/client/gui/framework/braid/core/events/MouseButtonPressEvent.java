package io.wispforest.gadget.client.gui.framework.braid.core.events;

import io.wispforest.gadget.client.gui.framework.braid.core.KeyModifiers;

public record MouseButtonPressEvent(int button, KeyModifiers modifiers) implements UserEvent {
    public MouseButtonPressEvent(int button, int modifiers) {
        this(button, new KeyModifiers(modifiers));
    }
}
