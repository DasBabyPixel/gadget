package io.wispforest.gadget.client.gui.framework.braid.widgets.textinput;

import io.wispforest.gadget.client.gui.framework.braid.core.Color;
import io.wispforest.gadget.client.gui.framework.braid.core.Insets;
import io.wispforest.gadget.client.gui.framework.braid.framework.BuildContext;
import io.wispforest.gadget.client.gui.framework.braid.framework.proxy.WidgetState;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.StatefulWidget;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.Widget;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.WidgetSetupCallback;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Box;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Padding;
import io.wispforest.gadget.client.gui.framework.braid.widgets.focus.Focusable;
import io.wispforest.gadget.client.gui.framework.braid.widgets.textinput.EditableText;
import io.wispforest.gadget.client.gui.framework.braid.widgets.textinput.TextEditingController;
import net.minecraft.network.chat.Style;
import net.minecraft.util.CommonColors;

public class TextBox extends StatefulWidget {

    public final TextEditingController controller;
    private final EditableText editableText;

    public TextBox(
        TextEditingController controller,
        WidgetSetupCallback<EditableText> setupCallback
    ) {
        this.controller = controller;
        this.editableText = new EditableText(
            controller,
            widget -> {
                setupCallback.setup(widget);
                widget.suggestion(widget.suggestion().copy().withStyle(style -> style.applyTo(Style.EMPTY.withColor(CommonColors.GRAY))));
            }
        );
    }

    @Override
    public WidgetState<TextBox> createState() {
        return new State();
    }

    public static class State extends WidgetState<TextBox> {

        private boolean focused = false;

        @Override
        public Widget build(BuildContext context) {
            return new Box(
                //TODO: use panel instead of box here
                this.focused ? Color.WHITE : new Color(CommonColors.LIGHT_GRAY),
                new Focusable(
                    widget -> widget
                        .focusGainedCallback(() -> this.setState(() -> this.focused = true))
                        .focusLostCallback(() -> this.setState(() -> this.focused = false))
                        .skipTraversal(true),
                    new Padding(
                        Insets.all(1),
                        new Box(
                            Color.BLACK,
                            new Padding(
                                Insets.all(2),
                                this.widget().editableText
                            )
                        )
                    )
                )
            );
        }
    }
}
