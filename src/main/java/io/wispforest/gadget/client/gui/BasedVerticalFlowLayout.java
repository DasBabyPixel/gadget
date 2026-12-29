package io.wispforest.gadget.client.gui;

import io.wispforest.gadget.client.gui.framework.ui.container.FlowLayout;
import io.wispforest.gadget.client.gui.framework.ui.core.Sizing;

// TODO: replace with just FlowLayout
public class BasedVerticalFlowLayout extends FlowLayout {
    public BasedVerticalFlowLayout(Sizing horizontalSizing, Sizing verticalSizing) {
        super(horizontalSizing, verticalSizing, Algorithm.VERTICAL);
    }
}
