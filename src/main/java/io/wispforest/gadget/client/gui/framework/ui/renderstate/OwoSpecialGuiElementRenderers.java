package io.wispforest.gadget.client.gui.framework.ui.renderstate;

import io.wispforest.gadget.client.gui.framework.braid.core.element.BraidBlockElement;
import io.wispforest.gadget.client.gui.framework.braid.core.element.BraidEntityElement;
import io.wispforest.gadget.client.gui.framework.braid.core.element.BraidItemElement;
import io.wispforest.gadget.client.gui.framework.ui.renderstate.EntityElementRenderState;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;

public class OwoSpecialGuiElementRenderers {
    public static void init() {
        PictureInPictureRendererRegistry.register(ctx -> new CubeMapElementRenderState.Renderer());
        PictureInPictureRendererRegistry.register(ctx -> new EntityElementRenderState.Renderer());
        PictureInPictureRendererRegistry.register(ctx -> new BlockElementRenderState.Renderer());
        PictureInPictureRendererRegistry.register(ctx -> new OwoItemElementRenderState.Renderer());

        PictureInPictureRendererRegistry.register(ctx -> new BraidEntityElement.Renderer());
        PictureInPictureRendererRegistry.register(ctx -> new BraidBlockElement.Renderer());
        PictureInPictureRendererRegistry.register(ctx -> new BraidItemElement.Renderer());
    }
}
