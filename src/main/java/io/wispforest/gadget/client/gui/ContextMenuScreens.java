package io.wispforest.gadget.client.gui;

import io.wispforest.gadget.client.gui.framework.ui.component.DropdownComponent;
import io.wispforest.gadget.client.gui.framework.ui.container.FlowLayout;
import io.wispforest.gadget.client.gui.framework.ui.container.UIContainers;
import io.wispforest.gadget.client.gui.framework.ui.layers.Layer;
import io.wispforest.gadget.client.gui.framework.ui.layers.Layers;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;

public class ContextMenuScreens {
    private static final Layer<Screen, FlowLayout> LAYER = Layers.add(
        UIContainers::verticalFlow,
        instance -> { },
        SelectWorldScreen.class, JoinMultiplayerScreen.class
    );

    public static void init() {

    }

    public static DropdownComponent contextMenuAt(Screen screen, double mouseX, double mouseY) {
        return GuiUtil.contextMenu(LAYER.getInstance(screen).adapter.rootComponent, mouseX, mouseY);
    }
}
