package io.wispforest.gadget.client.gui.framework.braid.widgets;

import io.wispforest.gadget.Gadget;
import io.wispforest.gadget.client.gui.framework.braid.core.Color;
import io.wispforest.gadget.client.gui.framework.braid.framework.BuildContext;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.StatelessWidget;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.Widget;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Sized;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.TextureWidget;
import net.minecraft.resources.Identifier;

public class BraidLogo extends StatelessWidget {
    @Override
    public Widget build(BuildContext context) {
        return new Sized(
            64, 64,
            new TextureWidget(
                TEXTURE_ID,
                TextureWidget.Wrap.STRETCH,
                Color.WHITE
            )
        );
    }

    private static final Identifier TEXTURE_ID = Gadget.id("textures/gui/braid_logo.png");
}
