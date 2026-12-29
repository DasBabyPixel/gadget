package io.wispforest.gadget.client.gui.framework.client.screens;

import io.netty.buffer.ByteBuf;
import io.wispforest.gadget.Gadget;
import io.wispforest.gadget.client.gui.framework.util.pond.OwoAbstractContainerMenuExtension;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class MenuNetworkingInternals {
    public static final Identifier SYNC_PROPERTIES = Gadget.id("sync_menu_properties");

    public static void init() {

        PayloadTypeRegistry.clientboundPlay().register(LocalPacket.ID, LocalPacket.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(LocalPacket.ID, LocalPacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SyncPropertiesPacket.ID, SyncPropertiesPacket.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(LocalPacket.ID, (payload, context) -> {
            var menu = context.player().containerMenu;

            if (menu == null) {
                Gadget.LOGGER.error("Received local packet for null ContainerMenu");
                return;
            }

            ((OwoAbstractContainerMenuExtension) menu).owo$handlePacket(payload, false);
        });
    }

    public record LocalPacket(int packetId, byte[] payload) implements CustomPacketPayload {
        public static final Type<LocalPacket> ID = new Type<>(Gadget.id("local_packet"));
        public static final StreamCodec<FriendlyByteBuf, LocalPacket> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, LocalPacket::packetId, ByteBufCodecs.BYTE_ARRAY, LocalPacket::payload, LocalPacket::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return ID;
        }
    }

    public record SyncPropertiesPacket(byte[] payload) implements CustomPacketPayload {
        public static final Type<SyncPropertiesPacket> ID = new Type<>(SYNC_PROPERTIES);
        public static final StreamCodec<ByteBuf, SyncPropertiesPacket> STREAM_CODEC = ByteBufCodecs.BYTE_ARRAY.map(SyncPropertiesPacket::new, SyncPropertiesPacket::payload);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return ID;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Client {
        public static void init() {
            ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
                if (screen instanceof MenuAccess<?> handled)
                    ((OwoAbstractContainerMenuExtension) handled.getMenu()).owo$attachToPlayer(client.player);
            });

            ClientPlayNetworking.registerGlobalReceiver(LocalPacket.ID, (payload, context) -> {
                var menu = context.player().containerMenu;

                if (menu == null) {
                    Gadget.LOGGER.error("Received local packet for null ContainerMenu");
                    return;
                }

                ((OwoAbstractContainerMenuExtension) menu).owo$handlePacket(payload, true);
            });

            ClientPlayNetworking.registerGlobalReceiver(SyncPropertiesPacket.ID, (payload, context) -> {
                var menu = context.player().containerMenu;

                if (menu == null) {
                    Gadget.LOGGER.error("Received sync properties packet for null ContainerMenu");
                    return;
                }

                ((OwoAbstractContainerMenuExtension) menu).owo$readPropertySync(payload);
            });
        }
    }
}
