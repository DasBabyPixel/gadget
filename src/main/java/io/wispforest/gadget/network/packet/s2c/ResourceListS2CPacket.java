package io.wispforest.gadget.network.packet.s2c;

import java.util.HashMap;
import java.util.Map;

import io.netty.buffer.ByteBuf;
import io.wispforest.gadget.Gadget;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ResourceListS2CPacket(Map<Identifier, Integer> resources) implements CustomPacketPayload {
    public static final Type<ResourceListS2CPacket> TYPE = new Type<>(Gadget.id("resource_list"));
    public static final StreamCodec<ByteBuf, ResourceListS2CPacket> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.map(HashMap::new, Identifier.STREAM_CODEC, ByteBufCodecs.INT), ResourceListS2CPacket::resources, ResourceListS2CPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
