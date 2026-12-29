package io.wispforest.gadget.network.packet.s2c;

import io.netty.buffer.ByteBuf;
import io.wispforest.gadget.Gadget;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ResourceDataS2CPacket(Identifier id, byte[] data) implements CustomPacketPayload {
    public static final Type<ResourceDataS2CPacket> TYPE = new Type<>(Gadget.id("resource_data"));
    public static final StreamCodec<ByteBuf, ResourceDataS2CPacket> STREAM_CODEC = StreamCodec.composite(Identifier.STREAM_CODEC, ResourceDataS2CPacket::id, ByteBufCodecs.BYTE_ARRAY, ResourceDataS2CPacket::data, ResourceDataS2CPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
