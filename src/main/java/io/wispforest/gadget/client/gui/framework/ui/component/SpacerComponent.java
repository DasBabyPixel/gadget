package io.wispforest.gadget.client.gui.framework.ui.component;

import io.wispforest.gadget.client.gui.framework.ui.base.BaseUIComponent;
import io.wispforest.gadget.client.gui.framework.ui.component.UIComponents;
import io.wispforest.gadget.client.gui.framework.ui.core.OwoUIGraphics;
import io.wispforest.gadget.client.gui.framework.ui.core.Sizing;
import io.wispforest.gadget.client.gui.framework.ui.parsing.UIParsing;
import org.w3c.dom.Element;

public class SpacerComponent extends BaseUIComponent {

    protected SpacerComponent(int percent) {
        this.sizing(Sizing.expand(percent));
    }

    @Override
    public void draw(OwoUIGraphics graphics, int mouseX, int mouseY, float partialTicks, float delta) {}

    public static SpacerComponent parse(Element element) {
        if (!element.hasAttribute("percent")) return UIComponents.spacer();
        return UIComponents.spacer(UIParsing.parseUnsignedInt(element.getAttributeNode("percent")));
    }
}
