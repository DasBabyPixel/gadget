package io.wispforest.gadget.client.gui.framework.braid.widgets.inspector;

import io.wispforest.gadget.Gadget;
import io.wispforest.gadget.client.gui.framework.braid.core.Alignment;
import io.wispforest.gadget.client.gui.framework.braid.core.Color;
import io.wispforest.gadget.client.gui.framework.braid.core.Insets;
import io.wispforest.gadget.client.gui.framework.braid.core.LayoutAxis;
import io.wispforest.gadget.client.gui.framework.braid.framework.BuildContext;
import io.wispforest.gadget.client.gui.framework.braid.framework.instance.WidgetInstance;
import io.wispforest.gadget.client.gui.framework.braid.framework.proxy.WidgetProxy;
import io.wispforest.gadget.client.gui.framework.braid.framework.proxy.WidgetState;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.StatefulWidget;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.Widget;
import io.wispforest.gadget.client.gui.framework.braid.widgets.SpriteWidget;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Align;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Box;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Builder;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Padding;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Sized;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Tooltip;
import io.wispforest.gadget.client.gui.framework.braid.widgets.button.Button;
import io.wispforest.gadget.client.gui.framework.braid.widgets.eventstream.StreamListenerState;
import io.wispforest.gadget.client.gui.framework.braid.widgets.flex.Flexible;
import io.wispforest.gadget.client.gui.framework.braid.widgets.flex.Row;
import io.wispforest.gadget.client.gui.framework.braid.widgets.label.DefaultLabelStyle;
import io.wispforest.gadget.client.gui.framework.braid.widgets.label.LabelStyle;
import io.wispforest.gadget.client.gui.framework.braid.widgets.scroll.DefaultScrollAnimationSettings;
import io.wispforest.gadget.client.gui.framework.braid.widgets.scroll.FlatScrollbar;
import io.wispforest.gadget.client.gui.framework.braid.widgets.scroll.ScrollAnimationSettings;
import io.wispforest.gadget.client.gui.framework.braid.widgets.scroll.ScrollableWithBars;
import io.wispforest.gadget.client.gui.framework.braid.widgets.sharedstate.SharedState;
import io.wispforest.gadget.client.gui.framework.braid.widgets.splitpane.SplitChild;
import io.wispforest.gadget.client.gui.framework.braid.widgets.splitpane.SplitPane;
import io.wispforest.gadget.client.gui.framework.braid.widgets.splitpane.SplitPaneStyle;
import io.wispforest.gadget.client.gui.framework.braid.widgets.stack.Stack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class InspectorWidget extends StatefulWidget {

    private final WidgetProxy rootProxy;
    private final WidgetInstance<?> rootInstance;
    private final BraidInspector inspector;

    public InspectorWidget(WidgetProxy rootProxy, WidgetInstance<?> rootInstance, BraidInspector inspector) {
        this.rootProxy = rootProxy;
        this.rootInstance = rootInstance;
        this.inspector = inspector;
    }

    @Override
    public WidgetState<InspectorWidget> createState() {
        return new State();
    }

    public static class State extends StreamListenerState<InspectorWidget> {

        public InspectorState inspectorState;
        public boolean alwaysOnTop = true;

        @Override
        public void init() {
            this.streamListen(widget -> widget.inspector.onRefresh(), unit -> setState(() -> {
            }));

            this.streamListen(widget -> widget.inspector.onReveal(), event -> this.inspectorState.setState(() -> {
                this.inspectorState.selectedElement = event.target();
                this.inspectorState.lastRevealEvent = event;
            }));
        }

        @Override
        public Widget build(BuildContext context) {
            return new DefaultScrollAnimationSettings(ScrollAnimationSettings.DEFAULT, new SharedState<>(() -> {
                var state = new InspectorState();
                state.revealSource = this.widget().inspector.onReveal();
                return state;
            }, new Builder(stateContext -> {
                this.inspectorState = SharedState.getWithoutDependency(stateContext, InspectorState.class);

                return new Box(Color.rgb(0x1d2026), new DefaultLabelStyle(new LabelStyle(null, null, Style.EMPTY.withFont(new FontDescription.Resource(Identifier.withDefaultNamespace("uniform"))), null), new SplitPane(LayoutAxis.HORIZONTAL, new SplitPaneStyle(1d, null, null, null, null, null), new SplitPane(LayoutAxis.HORIZONTAL, new SplitPaneStyle(1d, null, null, null, null, null), new SplitChild(pane -> pane.weight(0), new ScrollableWithBars(null, null, null, 3, (axis, controller) -> new FlatScrollbar(axis, controller, Color.rgb(0xabb0bf), Color.rgb(0xabb0bf)), new Align(Alignment.TOP_LEFT, new TreeView(new InspectorTreeNode.Proxy(this.widget().rootProxy))))), new Flexible(new Stack(new ScrollableWithBars(null, null, null, 3, (axis, controller) -> new FlatScrollbar(axis, controller, Color.rgb(0xabb0bf), Color.rgb(0xabb0bf)), new Align(Alignment.TOP_LEFT, new TreeView(new InspectorTreeNode.Instance(this.widget().rootInstance)))), new Align(Alignment.BOTTOM_RIGHT, new Padding(Insets.all(5), new Row(new Padding(Insets.horizontal(1)), List.of(new Sized(20, 20, new Tooltip(Component.literal(this.alwaysOnTop ? "window behavior:\nalways on top" : "window behavior:\nnormal"), new Button(() -> this.setState(() -> {
                    this.alwaysOnTop = !this.alwaysOnTop;
                    GLFW.glfwSetWindowAttrib(this.widget().inspector.currentWindow.backendWindow.handle(), GLFW.GLFW_FLOATING, this.alwaysOnTop ? GLFW.GLFW_TRUE : GLFW.GLFW_FALSE);
                }), new SpriteWidget(this.alwaysOnTop ? Gadget.id("braid_inspector_always_on_top") : Gadget.id("braid_inspector_not_always_on_top"))))), new Sized(20, 20, new Tooltip(Component.literal("reassemble app"), new Button(() -> this.widget().inspector.subject.rebuildRoot(), new SpriteWidget(Gadget.id("braid_inspector_reassemble"))))), new Sized(20, 20, new Tooltip(Component.literal("pick widget"), new Button(() -> this.widget().inspector.pick(BraidInspector.PickEvent.START), new SpriteWidget(Gadget.id("braid_inspector_pick")))))))))))), new SplitChild(pane -> pane.size(150), new InstanceDetails()))));
            })));
        }
    }
}
