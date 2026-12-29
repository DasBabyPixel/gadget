package io.wispforest.gadget.client.gui.framework.braid.widgets.slider.range;

@FunctionalInterface
public interface RangeSliderCallback {
    void accept(double newMin, double newMax);
}
