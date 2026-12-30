package io.wispforest.gadget.mixin.client.gui.framework.ui.layers;

import io.wispforest.gadget.client.gui.framework.ui.core.ParentUIComponent;
import io.wispforest.gadget.client.gui.framework.ui.layers.Layer;
import io.wispforest.gadget.client.gui.framework.ui.layers.Layers;
import io.wispforest.gadget.client.gui.framework.util.pond.OwoScreenExtension;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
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

    @Shadow public int width;
    @Shadow public int height;

    private final List<Layer<?, ?>.Instance> owo$instances = new ArrayList<>();
    private final List<Layer<?, ?>.Instance> owo$instancesView = Collections.unmodifiableList(this.owo$instances);
    private final Map<Layer<?, ?>, Layer<?, ?>.Instance> owo$layersToInstances = new HashMap<>();

    private boolean owo$layersInitialized = false;

    @SuppressWarnings("ConstantConditions")
    private Screen owo$this() {
        return (Screen) (Object) this;
    }

    @Inject(method = "fadeWidgets", at = @At("TAIL"))
    protected void fadeWidgets(float widgetFade, CallbackInfo ci) {
        for (var owo$instance : this.owo$instances) {
            owo$instance.adapter.setAlpha(widgetFade);
        }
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

        this.owo$instances.forEach(Layer.Instance::dispatchLayoutUpdates);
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
