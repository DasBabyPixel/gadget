package io.wispforest.gadget.client.gui.framework.util.pond;

import io.wispforest.gadget.client.gui.framework.client.screens.MenuNetworkingInternals;
import net.minecraft.world.entity.player.Player;

public interface OwoAbstractContainerMenuExtension {
    void owo$attachToPlayer(Player player);

    void owo$readPropertySync(MenuNetworkingInternals.SyncPropertiesPacket packet);

    void owo$handlePacket(MenuNetworkingInternals.LocalPacket packet, boolean clientbound);
}
