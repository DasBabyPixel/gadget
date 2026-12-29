package io.wispforest.gadget.mixin.client.gui.framework.ui.access;

import io.wispforest.gadget.client.gui.framework.ui.base.BaseOwoContainerScreen;
import io.wispforest.gadget.client.gui.framework.ui.core.OwoUIAdapter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = BaseOwoContainerScreen.class, remap = false)
public interface BaseOwoHandledScreenAccessor {
    @Accessor("uiAdapter")
    OwoUIAdapter<?> owo$getUIAdapter();
}
