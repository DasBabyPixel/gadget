package io.wispforest.gadget.client.gui.framework.braid.widgets.scroll;

import io.wispforest.gadget.client.gui.framework.braid.core.Insets;
import io.wispforest.gadget.client.gui.framework.braid.core.LayoutAxis;
import io.wispforest.gadget.client.gui.framework.braid.framework.BuildContext;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.StatelessWidget;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.Widget;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.LayoutBuilder;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.ListenableBuilder;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Padding;
import io.wispforest.gadget.client.gui.framework.braid.widgets.slider.SliderStyle;
import io.wispforest.gadget.client.gui.framework.braid.widgets.slider.slider.Slider;
import org.jetbrains.annotations.Nullable;

public class Scrollbar extends StatelessWidget {

    public final LayoutAxis axis;
    public final ScrollController controller;
    public final @Nullable Widget track;
    public final Widget handle;

    public Scrollbar(LayoutAxis axis, ScrollController controller, @Nullable Widget track, Widget handle) {
        this.axis = axis;
        this.controller = controller;
        this.track = track;
        this.handle = handle;
    }

    @Override
    public Widget build(BuildContext context) {
        return new ListenableBuilder(
            this.controller,
            buildContext -> {
                return new LayoutBuilder(
                    (ctx, constraints) -> {
                        var currentOffset = this.controller.offset;
                        var maxOffset = this.controller.maxOffset;

                        var containerSize = constraints.maxOnAxis(this.axis);
                        var childSize = containerSize + maxOffset;
                        var scrollbarLength = Math.floor(Math.min((containerSize / childSize) * containerSize, containerSize));

                        return maxOffset != 0 ? new Slider(
                            currentOffset,
                            widget -> widget
                                .style(new SliderStyle<>(
                                    this.track,
                                    active -> this.handle,
                                    Math.max(5, scrollbarLength),
                                    null
                                ))
                                .min(this.axis.choose(0d, maxOffset))
                                .max(this.axis.choose(maxOffset, 0d))
                                .axis(this.axis),
                            this.controller::jumpTo
                        ) : new Padding(Insets.none());
                    }
                );
            }
        );
    }
}
