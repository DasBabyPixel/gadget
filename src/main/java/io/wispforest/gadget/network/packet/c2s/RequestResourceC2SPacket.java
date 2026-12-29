package io.wispforest.gadget.network.packet.c2s;

import io.netty.buffer.ByteBuf;
import io.wispforest.gadget.Gadget;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record RequestResourceC2SPacket(Identifier id, int index) implements CustomPacketPayload {
    public static final Type<RequestResourceC2SPacket> TYPE = new Type<>(Gadget.id("request_resource"));
    public static final StreamCodec<ByteBuf, RequestResourceC2SPacket> STREAM_CODEC = StreamCodec.composite(Identifier.STREAM_CODEC, RequestResourceC2SPacket::id, ByteBufCodecs.VAR_INT, RequestResourceC2SPacket::index, RequestResourceC2SPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
