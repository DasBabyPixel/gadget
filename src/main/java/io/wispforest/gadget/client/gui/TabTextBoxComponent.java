package io.wispforest.gadget.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import io.wispforest.gadget.client.gui.framework.ui.component.TextBoxComponent;
import io.wispforest.gadget.client.gui.framework.ui.core.Sizing;
import net.minecraft.client.input.KeyEvent;

public class TabTextBoxComponent extends TextBoxComponent {
    public TabTextBoxComponent(Sizing horizontalSizing) {
        super(horizontalSizing);
    }

    @Override
    public boolean keyPressed(KeyEvent input) {
        if (input.key() == InputConstants.KEY_TAB) {
            // Pass the event to the root component.
            root().onKeyPress(input);

            return true;
        }

        return super.keyPressed(input);
    }
}
