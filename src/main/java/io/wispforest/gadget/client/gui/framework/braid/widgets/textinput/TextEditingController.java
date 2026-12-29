package io.wispforest.gadget.client.gui.framework.braid.widgets.textinput;

import io.wispforest.gadget.client.gui.framework.braid.core.ListenableValue;
import io.wispforest.gadget.client.gui.framework.braid.widgets.textinput.TextEditingValue;
import io.wispforest.gadget.client.gui.framework.braid.widgets.textinput.TextSelection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

public class TextEditingController extends ListenableValue<TextEditingValue> {

    public TextEditingController(String text, TextSelection selection) {
        super(new TextEditingValue(text, selection));
    }

    public TextEditingController(String text) {
        this(text, TextSelection.collapsed(text.length()));
    }

    public TextEditingController() {
        this("");
    }

    public Component createTextForRendering(Style baseStyle) {
        return Component.literal(this.value().text()).withStyle(style -> baseStyle.applyTo(baseStyle));
    }
}
