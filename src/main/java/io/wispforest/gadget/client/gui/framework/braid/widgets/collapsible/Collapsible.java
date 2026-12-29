package io.wispforest.gadget.client.gui.framework.braid.widgets.collapsible;

import io.wispforest.gadget.Gadget;
import io.wispforest.gadget.client.gui.framework.braid.core.Alignment;
import io.wispforest.gadget.client.gui.framework.braid.core.Color;
import io.wispforest.gadget.client.gui.framework.braid.core.Insets;
import io.wispforest.gadget.client.gui.framework.braid.framework.BuildContext;
import io.wispforest.gadget.client.gui.framework.braid.framework.proxy.WidgetState;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.StatefulWidget;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.Widget;
import io.wispforest.gadget.client.gui.framework.braid.widgets.SpriteWidget;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Align;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Box;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Center;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.MouseArea;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Padding;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Sized;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Visibility;
import io.wispforest.gadget.client.gui.framework.braid.widgets.flex.Column;
import io.wispforest.gadget.client.gui.framework.braid.widgets.flex.CrossAxisAlignment;
import io.wispforest.gadget.client.gui.framework.braid.widgets.flex.MainAxisAlignment;
import io.wispforest.gadget.client.gui.framework.braid.widgets.flex.Row;
import io.wispforest.gadget.client.gui.framework.braid.widgets.intents.Interactable;
import io.wispforest.gadget.client.gui.framework.braid.widgets.stack.Stack;
import io.wispforest.gadget.client.gui.framework.braid.widgets.stack.StackBase;

import java.util.ArrayList;

public class Collapsible extends StatefulWidget {

    public final boolean showVerticalRule;

    public final boolean collapsed;
    public final CollapsibleCallback onToggled;

    public final Widget title;
    public final Widget content;

    public Collapsible(boolean showVerticalRule, boolean collapsed, CollapsibleCallback onToggled, Widget title, Widget content) {
        this.showVerticalRule = showVerticalRule;
        this.collapsed = collapsed;
        this.onToggled = onToggled;
        this.title = title;
        this.content = content;
    }

    @Override
    public WidgetState<Collapsible> createState() {
        return new State();
    }

    public static class State extends WidgetState<Collapsible> {

        public boolean hovered = false;

        @Override
        public Widget build(BuildContext context) {
            var body = new ArrayList<Widget>();

            if (this.widget().showVerticalRule) {
                body.add(new Align(Alignment.LEFT, new Padding(Insets.left(6), new Sized(1, Double.POSITIVE_INFINITY, new Box(this.hovered ? Color.WHITE : Color.mix(.5f, Color.WHITE, Color.BLACK))))));
            }

            body.add(new StackBase(this.widget().showVerticalRule ? new Padding(Insets.left(10), this.widget().content) : this.widget().content));

            return new Column(new MouseArea(widget -> widget
                    .enterCallback(this.widget().showVerticalRule ? () -> this.setState(() -> this.hovered = true) : null)
                    .exitCallback(this.widget().showVerticalRule ? () -> this.setState(() -> this.hovered = false) : null), new Row(MainAxisAlignment.START, CrossAxisAlignment.CENTER, new Sized(12, 12, Interactable.primary(() -> this.widget().onToggled.onToggled(!this.widget().collapsed), new Center(new SpriteWidget(Gadget.id(this.widget().collapsed ? "braid_collapsible_closed" : "braid_collapsible_open"))))), this.widget().title)), new Visibility(!this.widget().collapsed, new Stack(body)));
        }
    }
}
