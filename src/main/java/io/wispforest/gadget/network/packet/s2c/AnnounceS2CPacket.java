package io.wispforest.gadget.network.packet.s2c;

import io.netty.buffer.ByteBuf;
import io.wispforest.gadget.Gadget;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record AnnounceS2CPacket(boolean canReplaceStacks, boolean canRequestServerData) implements CustomPacketPayload {
    public static final Type<AnnounceS2CPacket> TYPE = new Type<>(Gadget.id("announce"));
    public static final StreamCodec<ByteBuf, AnnounceS2CPacket> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, AnnounceS2CPacket::canReplaceStacks, ByteBufCodecs.BOOL, AnnounceS2CPacket::canRequestServerData, AnnounceS2CPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
