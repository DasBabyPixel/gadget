package io.wispforest.gadget.client.gui.framework.braid.widgets.slider.xlyder;

@FunctionalInterface
public interface XlyderCallback {
    void accept(double newX, double newY);
}
