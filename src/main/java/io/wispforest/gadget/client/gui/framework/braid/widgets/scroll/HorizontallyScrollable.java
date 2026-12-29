package io.wispforest.gadget.client.gui.framework.braid.widgets.scroll;

import io.wispforest.gadget.client.gui.framework.braid.framework.widget.Widget;
import io.wispforest.gadget.client.gui.framework.braid.widgets.scroll.ScrollAnimationSettings;
import org.jetbrains.annotations.Nullable;

public class HorizontallyScrollable extends Scrollable {
    public HorizontallyScrollable(@Nullable ScrollController controller, @Nullable ScrollAnimationSettings animationSettings, Widget child) {
        super(true, false, controller, null, animationSettings, child);
    }

    public HorizontallyScrollable(Widget child) {
        this(null, null, child);
    }
}
