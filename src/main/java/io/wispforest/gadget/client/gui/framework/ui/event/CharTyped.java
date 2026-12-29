package io.wispforest.gadget.client.gui.framework.ui.event;

import io.wispforest.gadget.client.gui.framework.util.EventStream;
import net.minecraft.client.input.CharacterEvent;

public interface CharTyped {
    boolean onCharTyped(CharacterEvent input);

    static EventStream<CharTyped> newStream() {
        return new EventStream<>(subscribers -> (input) -> {
            var anyTriggered = false;
            for (var subscriber : subscribers) {
                anyTriggered |= subscriber.onCharTyped(input);
            }
            return anyTriggered;
        });
    }
}
