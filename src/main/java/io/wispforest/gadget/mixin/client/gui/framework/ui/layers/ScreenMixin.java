package io.wispforest.gadget.mixin.client.gui.framework.ui.layers;

import io.wispforest.gadget.client.gui.framework.ui.core.ParentUIComponent;
import io.wispforest.gadget.client.gui.framework.ui.core.UIComponent;
import io.wispforest.gadget.client.gui.framework.ui.layers.Layer;
import io.wispforest.gadget.client.gui.framework.ui.layers.Layers;
import io.wispforest.gadget.client.gui.framework.util.pond.OwoScreenExtension;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mixin(value = Screen.class, priority = 1100)
public abstract class ScreenMixin extends AbstractContainerEventHandler implements OwoScreenExtension {

    @Shadow
    public int width;
    @Shadow
    public int height;
    @Final
    @Shadow
    private List<GuiEventListener> children;

    @Unique
    private final List<Layer<?, ?>.Instance> owo$instances = new ArrayList<>();
    @Unique
    private final List<Layer<?, ?>.Instance> owo$instancesView = Collections.unmodifiableList(this.owo$instances);
    @Unique
    private final Map<Layer<?, ?>, Layer<?, ?>.Instance> owo$layersToInstances = new HashMap<>();

    @Unique
    private boolean owo$layersInitialized = false;

    @Override
    public void setFocused(GuiEventListener focused) {
        var old = this.getFocused();
        if (old != focused) {
            for (var instance : this.owo$instances) {
                if (instance.adapter != old) continue;
                var handler = instance.adapter.rootComponent.focusHandler();
                if (handler != null) handler.focus(null, UIComponent.FocusSource.MOUSE_CLICK);
            }
        }
        super.setFocused(focused);
    }

    @Unique
    @SuppressWarnings("ConstantConditions")
    private Screen owo$this() {
        return (Screen) (Object) this;
    }

    @SuppressWarnings("unchecked")
    @Override
    public void owo$updateLayers() {
        if (this.owo$layersInitialized) {
            for (var instance : this.owo$instances) {
                instance.resize(this.width, this.height);
            }
        } else {
            for (var layer : Layers.getLayers((Class<Screen>) this.owo$this().getClass())) {
                var instance = layer.instantiate(this.owo$this());
                this.owo$instances.add(instance);
                this.owo$layersToInstances.put(layer, instance);

                instance.adapter.inflateAndMount();
            }

            this.owo$layersInitialized = true;
        }

        for (var owo$instance : owo$instances) {
            owo$instance.dispatchLayoutUpdates();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <S extends Screen, R extends ParentUIComponent> Layer<S, R>.Instance owo$getInstance(Layer<S, R> layer) {
        return (Layer<S, R>.Instance) this.owo$layersToInstances.get(layer);
    }

    @Override
    public List<Layer<?, ?>.Instance> owo$getInstancesView() {
        return this.owo$instancesView;
    }
}
