package io.wispforest.gadget.network;

import io.wispforest.gadget.Gadget;
import io.wispforest.gadget.desc.FieldObjects;
import io.wispforest.gadget.desc.edit.PrimitiveEditTypes;
import io.wispforest.gadget.network.packet.c2s.FieldDataRequestC2SPacket;
import io.wispforest.gadget.network.packet.c2s.FieldDataSetNbtCompoundC2SPacket;
import io.wispforest.gadget.network.packet.c2s.FieldDataSetPrimitiveC2SPacket;
import io.wispforest.gadget.network.packet.c2s.ListResourcesC2SPacket;
import io.wispforest.gadget.network.packet.c2s.OpenFieldDataScreenC2SPacket;
import io.wispforest.gadget.network.packet.c2s.ReplaceStackC2SPacket;
import io.wispforest.gadget.network.packet.c2s.RequestResourceC2SPacket;
import io.wispforest.gadget.network.packet.s2c.AnnounceS2CPacket;
import io.wispforest.gadget.network.packet.s2c.FieldDataErrorS2CPacket;
import io.wispforest.gadget.network.packet.s2c.FieldDataResponseS2CPacket;
import io.wispforest.gadget.network.packet.s2c.OpenFieldDataScreenS2CPacket;
import io.wispforest.gadget.network.packet.s2c.ResourceDataS2CPacket;
import io.wispforest.gadget.network.packet.s2c.ResourceListS2CPacket;
import io.wispforest.gadget.util.ResourceUtil;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import it.unimi.dsi.fastutil.objects.ReferenceSets;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

import java.io.IOException;
import java.util.HashMap;
import java.util.Set;

public final class GadgetNetworking {
    public static final Channel CHANNEL = new Channel();
    private GadgetNetworking() {

    }

    public static void init() {
        PrimitiveEditTypes.init();
        var serverboundPlay = PayloadTypeRegistry.serverboundPlay();
        serverboundPlay.register(OpenFieldDataScreenC2SPacket.TYPE, OpenFieldDataScreenC2SPacket.STREAM_CODEC);
        serverboundPlay.register(FieldDataRequestC2SPacket.TYPE, FieldDataRequestC2SPacket.STREAM_CODEC);
        serverboundPlay.register(FieldDataSetPrimitiveC2SPacket.TYPE, FieldDataSetPrimitiveC2SPacket.STREAM_CODEC);
        serverboundPlay.register(FieldDataSetNbtCompoundC2SPacket.TYPE, FieldDataSetNbtCompoundC2SPacket.STREAM_CODEC);
        serverboundPlay.register(ReplaceStackC2SPacket.TYPE, ReplaceStackC2SPacket.STREAM_CODEC);
        serverboundPlay.register(ListResourcesC2SPacket.TYPE, ListResourcesC2SPacket.STREAM_CODEC);
        serverboundPlay.register(RequestResourceC2SPacket.TYPE, RequestResourceC2SPacket.STREAM_CODEC);

        var clientboundPlay = PayloadTypeRegistry.clientboundPlay();
        clientboundPlay.register(AnnounceS2CPacket.TYPE, AnnounceS2CPacket.STREAM_CODEC);
        clientboundPlay.register(FieldDataErrorS2CPacket.TYPE, FieldDataErrorS2CPacket.STREAM_CODEC);
        clientboundPlay.register(FieldDataResponseS2CPacket.TYPE, FieldDataResponseS2CPacket.STREAM_CODEC);
        clientboundPlay.register(OpenFieldDataScreenS2CPacket.TYPE, OpenFieldDataScreenS2CPacket.STREAM_CODEC);
        clientboundPlay.register(ResourceDataS2CPacket.TYPE, ResourceDataS2CPacket.STREAM_CODEC);
        clientboundPlay.register(ResourceListS2CPacket.TYPE, ResourceListS2CPacket.STREAM_CODEC);

        CHANNEL.registerServerbound(OpenFieldDataScreenC2SPacket.TYPE, (packet, access) -> {
            if (!Permissions.check(access.player(), "gadget.inspect", 4)) {
                access.player().sendSystemMessage(Component.translatable("message.gadget.fail.permissions"), true);
                return;
            }


            Object target = packet.target().resolve(access.player().level());

            if (target == null) {
                access.player().sendSystemMessage(Component.translatable("message.gadget.fail.notfound"), true);
                return;
            }

            var data = FieldObjects.fromObject(target, Set.of());
            var fields = FieldObjects.getData(target, ReferenceSets.singleton(target), 0, -1);

            CHANNEL.serverHandle(access.player()).send(new OpenFieldDataScreenS2CPacket(
                packet.target(),
                new FieldData(data, false, true),
                fields
            ));
        });

        CHANNEL.registerServerbound(FieldDataRequestC2SPacket.TYPE, (packet, access) -> {
            if (!Permissions.check(access.player(), "gadget.inspect", 4)) {
                MutableComponent errText = Component.translatable("message.gadget.fail.permissions");
                CHANNEL.serverHandle(access.player()).send(packet.replyWithError(errText));
                access.player().sendSystemMessage(errText, true);
                return;
            }

            try {
                Object target = packet.target().resolve(access.player().level());

                if (target == null) {
                    MutableComponent errText = Component.translatable("message.gadget.fail.notfound");
                    CHANNEL.serverHandle(access.player()).send(packet.replyWithError(errText));
                    access.player().sendSystemMessage(errText, true);
                    return;
                }

                Object[] real = packet.path().toRealPath(target);

                var fields = FieldObjects.getData(real[real.length - 1], new ReferenceOpenHashSet<>(real), packet.from(), packet.limit());

                CHANNEL.serverHandle(access.player()).send(new FieldDataResponseS2CPacket(packet.target(), packet.path(), fields));
            } catch (Exception e) {
                MutableComponent errText = Component.literal(e.toString());
                CHANNEL.serverHandle(access.player()).send(packet.replyWithError(errText));
                Gadget.LOGGER.error("Encountered error while gathering field data for {}.{}", packet.target(), packet.path(), e);
                access.player().sendSystemMessage(errText, true);
            }
        });

        CHANNEL.registerServerbound(FieldDataSetPrimitiveC2SPacket.TYPE, (packet, access) -> {
            if (!Permissions.check(access.player(), "gadget.inspect", 4)) {
                access.player().sendSystemMessage(Component.translatable("message.gadget.fail.permissions"), true);
                return;
            }


            Object target = packet.target().resolve(access.player().level());

            if (target == null) {
                access.player().sendSystemMessage(Component.translatable("message.gadget.fail.notfound"), true);
                return;
            }

            packet.path().set(target, packet.data().toObject());
        });

        CHANNEL.registerServerbound(FieldDataSetNbtCompoundC2SPacket.TYPE, (packet, access) -> {
            if (!Permissions.check(access.player(), "gadget.inspect", 4)) {
                access.player().sendSystemMessage(Component.translatable("message.gadget.fail.permissions"), true);
                return;
            }

            Object target = packet.target().resolve(access.player().level());

            if (target == null) {
                access.player().sendSystemMessage(Component.translatable("message.gadget.fail.notfound"), true);
                return;
            }

            packet.path().set(target, packet.data());
        });

        CHANNEL.registerServerbound(ReplaceStackC2SPacket.TYPE, (packet, access) -> {
            if (!Permissions.check(access.player(), "gadget.replaceStack", 4)) {
                access.player().sendSystemMessage(Component.translatable("message.gadget.fail.permissions"));
                return;
            }

            AbstractContainerMenu screenHandler = access.player().containerMenu;

            if (screenHandler == null)
                return;

            screenHandler.slots.get(packet.slotId()).setByPlayer(packet.stack());
        });

        CHANNEL.registerServerbound(ListResourcesC2SPacket.TYPE, (packet, access) -> {
            if (!Permissions.check(access.player(), "gadget.requestServerData", 4)) {
                access.player().sendSystemMessage(Component.translatable("message.gadget.fail.permissions"), true);
                return;
            }

            var resources =
                ResourceUtil.collectAllResources(access.runtime().getResourceManager());
            var network = new HashMap<Identifier, Integer>();

            for (var entry : resources.entrySet())
                network.put(entry.getKey(), entry.getValue().size());

            CHANNEL.serverHandle(access.player()).send(new ResourceListS2CPacket(network));
        });

        CHANNEL.registerServerbound(RequestResourceC2SPacket.TYPE, (packet, access) -> {
            if (!Permissions.check(access.player(), "gadget.requestServerData", 4)) {
                access.player().sendSystemMessage(Component.translatable("message.gadget.fail.permissions"), true);
                return;
            }

            var resources = access.runtime().getResourceManager().getResourceStack(packet.id());

            try {
                CHANNEL.serverHandle(access.player()).send(
                    new ResourceDataS2CPacket(packet.id(), resources.get(packet.index()).open().readAllBytes()));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload packet) {
        if (ServerPlayNetworking.canSend(player, packet.type())) {
            ServerPlayNetworking.send(player, packet);
        }
    }

    private static void sendRequestError(FieldDataRequestC2SPacket packet, ServerPlayNetworking.Context access, MutableComponent message) {
        sendToPlayer(access.player(), packet.replyWithError(message));
        access.player().sendSystemMessage(message, true);
    }

    public static class Channel {
        private final ClientHandle clientHandle = new ClientHandle();

        public <T extends CustomPacketPayload> void registerClientbound(CustomPacketPayload.Type<T> type, ClientPacketListener<T> listener) {
            ClientPlayNetworking.registerGlobalReceiver(type, (payload, context) -> context
                    .client()
                    .execute(() -> listener.handle(payload, new ClientContext(context))));
        }

        public <T extends CustomPacketPayload> void registerServerbound(CustomPacketPayload.Type<T> type, ServerPacketListener<T> listener) {
            ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) -> context
                    .server()
                    .execute(() -> listener.handle(payload, new ServerContext(context))));
        }

        public ServerHandle serverHandle(ServerPlayer player) {
            return new ServerHandle(player);
        }

        public ClientHandle clientHandle() {
            return clientHandle;
        }
    }

    public static class ServerHandle {
        private final ServerPlayer player;

        public ServerHandle(ServerPlayer player) {
            this.player = player;
        }

        public void send(CustomPacketPayload packet) {
            ServerPlayNetworking.send(player, packet);
        }
    }

    public static class ClientHandle {
        public boolean canSend(CustomPacketPayload.Type<?> type) {
            return ClientPlayNetworking.canSend(type);
        }

        public void send(CustomPacketPayload packet) {
            ClientPlayNetworking.send(packet);
        }

        public void sendSafe(CustomPacketPayload packet) {
            if (ClientPlayNetworking.canSend(packet.type())) {
                ClientPlayNetworking.send(packet);
            }
        }
    }

    public static class ServerContext {
        private final ServerPlayNetworking.Context context;

        public ServerContext(ServerPlayNetworking.Context context) {
            this.context = context;
        }

        public MinecraftServer runtime() {
            return context.server();
        }

        public ServerPlayer player() {
            return context.player();
        }
    }

    public static class ClientContext {
        private final ClientPlayNetworking.Context context;

        public ClientContext(ClientPlayNetworking.Context context) {
            this.context = context;
        }

        public Minecraft runtime() {
            return context.client();
        }
    }

    public interface ServerPacketListener<T> {
        void handle(T packet, ServerContext access);
    }

    public interface ClientPacketListener<T> {
        void handle(T packet, ClientContext access);
    }
}
