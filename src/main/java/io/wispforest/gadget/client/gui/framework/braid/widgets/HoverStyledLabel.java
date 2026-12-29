package io.wispforest.gadget.client.gui.framework.braid.widgets;

import io.wispforest.gadget.client.gui.framework.braid.framework.BuildContext;
import io.wispforest.gadget.client.gui.framework.braid.framework.proxy.WidgetState;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.StatefulWidget;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.Widget;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.MouseArea;
import io.wispforest.gadget.client.gui.framework.braid.widgets.label.Label;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

public class HoverStyledLabel extends StatefulWidget {

    public final Component defaultText;
    public final Style hoverStyle;

    public HoverStyledLabel(Component defaultText, Style hoverStyle) {
        this.defaultText = defaultText;
        this.hoverStyle = hoverStyle;
    }

    @Override
    public WidgetState<HoverStyledLabel> createState() {
        return new State();
    }

    public static class State extends WidgetState<HoverStyledLabel> {

        private boolean hovered = false;

        @Override
        public Widget build(BuildContext context) {
            return new MouseArea(
                widget -> widget
                    .enterCallback(() -> setState(() -> this.hovered = true))
                    .exitCallback(() -> setState(() -> this.hovered = false)),
                new Label(this.hovered ? this.widget().defaultText.copy().withStyle(this.widget().hoverStyle) : this.widget().defaultText)
            );
        }
    }
}
