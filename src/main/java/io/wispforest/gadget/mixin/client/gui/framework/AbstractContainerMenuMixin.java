package io.wispforest.gadget.mixin.client.gui.framework;

import io.netty.buffer.Unpooled;
import io.wispforest.gadget.client.gui.framework.client.screens.MenuNetworkingInternals;
import io.wispforest.gadget.client.gui.framework.client.screens.OwoAbstractContainerMenu;
import io.wispforest.gadget.client.gui.framework.client.screens.ScreenhandlerMessageData;
import io.wispforest.gadget.client.gui.framework.client.screens.SyncedProperty;
import io.wispforest.gadget.client.gui.framework.network.NetworkException;
import io.wispforest.gadget.client.gui.framework.util.pond.OwoAbstractContainerMenuExtension;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin implements OwoAbstractContainerMenu, OwoAbstractContainerMenuExtension {

    @Shadow
    private boolean suppressRemoteUpdates;

    @Unique
    private final List<SyncedProperty<?>> properties = new ArrayList<>();

    @Unique
    private final Map<String, ScreenhandlerMessageData<?>> messages = new LinkedHashMap<>();
    @Unique
    private final List<ScreenhandlerMessageData<?>> clientBoundMessages = new ArrayList<>();
    @Unique
    private final List<ScreenhandlerMessageData<?>> serverBoundMessages = new ArrayList<>();

    @Unique
    private Player player = null;

    @Override
    public void owo$attachToPlayer(Player player) {
        this.player = player;
    }

    @Override
    public Player player() {
        return this.player;
    }

    @Override
    public <R extends Record> void addServerboundMessage(String channel, StreamCodec<? super RegistryFriendlyByteBuf, R> streamCodec, Consumer<R> handler) {
        int id = this.serverBoundMessages.size();

        var messageData = new ScreenhandlerMessageData<>(id, false, channel, streamCodec, handler);
        this.serverBoundMessages.add(messageData);

        if (this.messages.put(channel, messageData) != null) {
            throw new NetworkException(channel + " is already registered as a message!");
        }
    }

    @Override
    public <R extends Record> void addClientboundMessage(String channel, StreamCodec<? super RegistryFriendlyByteBuf, R> streamCodec, Consumer<R> handler) {
        int id = this.clientBoundMessages.size();

        var messageData = new ScreenhandlerMessageData<>(id, true, channel, streamCodec, handler);
        this.clientBoundMessages.add(messageData);

        if (this.messages.put(channel, messageData) != null) {
            throw new NetworkException(channel + " is already registered as a message!");
        }
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public <R extends Record> void sendMessage(String channel, @NotNull R message) {
        if (this.player == null) {
            throw new NetworkException("Tried to send a message before player was attached");
        }

        ScreenhandlerMessageData messageData = this.messages.get(channel);

        if (messageData == null) {
            throw new NetworkException("Tried to send message of unknown type " + channel);
        }

        var buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), this.player.registryAccess());
        messageData.streamCodec().encode(buf, message);

        var packet = new MenuNetworkingInternals.LocalPacket(messageData.id(), Arrays.copyOf(buf.array(), buf.readableBytes()));
        buf.release();

        if (messageData.clientbound()) {
            if (!(this.player instanceof ServerPlayer serverPlayer)) {
                throw new NetworkException("Tried to send clientbound message on the server");
            }

            ServerPlayNetworking.send(serverPlayer, packet);
        } else {
            if (!this.player.level().isClientSide()) {
                throw new NetworkException("Tried to send serverbound message on the client");
            }

            this.owo$sendToServer(packet);
        }
    }

    @Unique
    @Environment(EnvType.CLIENT)
    private void owo$sendToServer(CustomPacketPayload payload) {
        ClientPlayNetworking.send(payload);
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void owo$handlePacket(MenuNetworkingInternals.LocalPacket packet, boolean clientbound) {
        ScreenhandlerMessageData messageData = (clientbound ? this.clientBoundMessages : this.serverBoundMessages).get(packet.packetId());

        var buf = new RegistryFriendlyByteBuf(Unpooled.copiedBuffer(packet.payload()), this.player.registryAccess());
        var pl = messageData.streamCodec().decode(buf);
        buf.release();

        messageData.handler().accept(pl);
    }

    @Override
    public <T> SyncedProperty<T> createProperty(String channel, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec, T initial) {
        var prop = new SyncedProperty<>(this.properties.size(), streamCodec, initial, (AbstractContainerMenu) (Object) this);
        this.properties.add(prop);
        return prop;
    }

    @Override
    public void owo$readPropertySync(MenuNetworkingInternals.SyncPropertiesPacket packet) {
        var buf = new RegistryFriendlyByteBuf(Unpooled.copiedBuffer(packet.payload()), this.player.registryAccess());
        int count = buf.readVarInt();

        for (int i = 0; i < count; i++) {
            int idx = buf.readVarInt();
            this.properties.get(idx).read(buf);
        }
        buf.release();
    }

    @Inject(method = "sendAllDataToRemote", at = @At("RETURN"))
    private void syncOnSyncState(CallbackInfo ci) {
        this.syncProperties();
    }

    @Inject(method = "broadcastChanges", at = @At("RETURN"))
    private void syncOnSendContentUpdates(CallbackInfo ci) {
        if (suppressRemoteUpdates) return;

        this.syncProperties();
    }

    @Unique
    private void syncProperties() {
        if (this.player == null) return;
        if (!(this.player instanceof ServerPlayer player)) return;

        int count = 0;

        for (var property : this.properties) {
            if (property.needsSync()) count++;
        }

        if (count == 0) return;

        var buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), this.player.registryAccess());
        buf.writeVarInt(count);

        for (var prop : properties) {
            if (!prop.needsSync()) continue;

            buf.writeVarInt(prop.index());
            prop.write(buf);
        }

        ServerPlayNetworking.send(player, new MenuNetworkingInternals.SyncPropertiesPacket(Arrays.copyOf(buf.array(), buf.readableBytes())));
        buf.release();
    }

}
