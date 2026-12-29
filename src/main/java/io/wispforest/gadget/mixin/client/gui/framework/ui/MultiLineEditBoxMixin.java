package io.wispforest.gadget.mixin.client.gui.framework.ui;

import io.wispforest.gadget.client.gui.framework.ui.core.UIComponent;
import io.wispforest.gadget.client.gui.framework.ui.inject.GreedyInputUIComponent;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(MultiLineEditBox.class)
public abstract class MultiLineEditBoxMixin extends AbstractScrollArea implements GreedyInputUIComponent {

    public MultiLineEditBoxMixin(int x, int y, int width, int height, Component message, ScrollbarSettings scrollbarSettings) {
        super(x, y, width, height, message, scrollbarSettings);
    }

    @Override
    public void onFocusGained(UIComponent.FocusSource source) {
        super.onFocusGained(source);
        this.setFocused(true);
    }
}
