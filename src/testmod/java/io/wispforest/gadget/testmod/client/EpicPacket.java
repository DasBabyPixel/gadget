package io.wispforest.gadget.testmod.client;

import io.wispforest.gadget.Gadget;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

public record EpicPacket(String maldenhagen) implements CustomPacketPayload {
    public static final Type<EpicPacket> TYPE = new Type<>(Gadget.id("epic"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EpicPacket> CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8,
        EpicPacket::maldenhagen,
        EpicPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
