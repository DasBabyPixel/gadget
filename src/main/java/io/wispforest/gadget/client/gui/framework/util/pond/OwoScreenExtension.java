package io.wispforest.gadget.client.gui.framework.util.pond;

import io.wispforest.gadget.client.gui.framework.ui.core.ParentUIComponent;
import io.wispforest.gadget.client.gui.framework.ui.layers.Layer;
import net.minecraft.client.gui.screens.Screen;

import java.util.List;

public interface OwoScreenExtension {
    List<Layer<?, ?>.Instance> owo$getInstancesView();
    <S extends Screen, R extends ParentUIComponent> Layer<S, R>.Instance owo$getInstance(Layer<S, R> layer);

    void owo$updateLayers();

}
