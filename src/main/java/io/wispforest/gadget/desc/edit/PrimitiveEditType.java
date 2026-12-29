package io.wispforest.gadget.desc.edit;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public interface PrimitiveEditType<T> {
    StreamCodec<ByteBuf, PrimitiveEditType<?>> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(PrimitiveEditTypes::getByName, PrimitiveEditTypes::getName);
    T fromPacket(String repr);
    String toPacket(T value);
}
