package io.wispforest.gadget.client.gui.framework.ui.core.adapters;

import io.wispforest.gadget.client.gui.framework.ui.core.OwoUIGraphics;
import io.wispforest.gadget.client.gui.framework.ui.core.ParentUIComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class OwoUIAdapterWidget<R extends ParentUIComponent> extends AbstractWidget implements OwoUIAdapterBase<R> {
    private final State<R> state;

    public OwoUIAdapterWidget(int x, int y, int width, int height, R rootComponent) {
        super(x, y, width, height, Component.empty());
        this.state = new State<>(this, x, y, width, height, rootComponent);
    }

    @Override
    public void setAlpha(float alpha) {
        for (var child : this.state.rootComponent.children()) {
            if (child instanceof AbstractWidget widget) {
                widget.setAlpha(alpha);
            }
        }
    }

    @Override
    public State<R> owo$renderState() {
        return state;
    }

    @Override
    protected void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        OwoUIAdapterBase.super.extractRenderState(graphics, mouseX, mouseY, a);
    }

    @Override
    protected void extractTooltipForNextRenderPass(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (graphics.deferredTooltip == null) {
            graphics.deferredTooltip = () -> {
                var partialTicks = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaTicks();
                this.drawTooltip(OwoUIGraphics.of(graphics), mouseX, mouseY, partialTicks);
            };
        }
    }

    @Override
    public @Nullable ComponentPath nextFocusPath(@NonNull FocusNavigationEvent navigationEvent) {
        return OwoUIAdapterBase.super.nextFocusPath(navigationEvent);
    }

    @Override
    public boolean isFocused() {
        return OwoUIAdapterBase.super.isFocused();
    }

    @Override
    public void setFocused(boolean focused) {
        OwoUIAdapterBase.super.setFocused(focused);
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
    }
}
