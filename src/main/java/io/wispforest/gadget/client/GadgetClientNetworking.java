package io.wispforest.gadget.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class GadgetClientNetworking {
    private GadgetClientNetworking() {
    }

    public static void init() {
    }

    public static void sendToServer(CustomPacketPayload packet) {
        if (canSendToServer(packet.type())) {
            ClientPlayNetworking.send(packet);
        }
    }

    public static boolean canSendToServer(CustomPacketPayload.Type<?> type) {
        return ClientPlayNetworking.canSend(type);
    }
}
