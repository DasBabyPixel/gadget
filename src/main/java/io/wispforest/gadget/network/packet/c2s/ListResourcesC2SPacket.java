package io.wispforest.gadget.network.packet.c2s;

import io.netty.buffer.ByteBuf;
import io.wispforest.gadget.Gadget;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ListResourcesC2SPacket() implements CustomPacketPayload {
    public static final Type<ListResourcesC2SPacket> TYPE = new Type<>(Gadget.id("list_resources"));
    public static final StreamCodec<ByteBuf, ListResourcesC2SPacket> STREAM_CODEC = StreamCodec.unit(new ListResourcesC2SPacket());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
