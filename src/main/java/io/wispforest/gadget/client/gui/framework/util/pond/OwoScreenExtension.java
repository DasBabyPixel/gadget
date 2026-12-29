package io.wispforest.gadget.client.gui.framework.util.pond;

import io.wispforest.gadget.client.gui.framework.braid.core.AppState;
import io.wispforest.gadget.client.gui.framework.braid.util.layers.BraidLayersBinding;
import io.wispforest.gadget.client.gui.framework.ui.core.ParentUIComponent;
import io.wispforest.gadget.client.gui.framework.ui.layers.Layer;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface OwoScreenExtension {
    List<Layer<?, ?>.Instance> owo$getInstancesView();
    <S extends Screen, R extends ParentUIComponent> Layer<S, R>.Instance owo$getInstance(Layer<S, R> layer);

    void owo$updateLayers();

    // ---

    void owo$setBraidLayersState(BraidLayersBinding.LayersState state);
    @Nullable BraidLayersBinding.LayersState owo$getBraidLayersState();
    default @Nullable AppState owo$getBraidLayersApp() {
        var state = this.owo$getBraidLayersState();
        if (state == null) {
            return null;
        }

        return state.app();
    }

}
