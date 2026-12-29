package io.wispforest.gadget.mixin.client.gui.framework.braid;

import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GameRenderer.class)
public interface GameRendererAccessor {
    @Accessor("guiRenderer")
    GuiRenderer owo$getGuiRenderer();

    @Accessor("fogRenderer")
    FogRenderer owo$getFogRenderer();
}
