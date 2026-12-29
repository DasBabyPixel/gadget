package io.wispforest.gadget.client.gui.framework.braid.widgets.slider.slider;

@FunctionalInterface
public interface SliderCallback {
    void accept(double newValue);
}
