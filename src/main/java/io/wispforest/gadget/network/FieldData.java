package io.wispforest.gadget.network;

import io.netty.buffer.ByteBuf;
import io.wispforest.gadget.desc.FieldObject;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record FieldData(FieldObject obj, boolean isMixin, boolean isFinal) {
    public static final StreamCodec<ByteBuf, FieldData> STREAM_CODEC = StreamCodec.composite(FieldObject.STREAM_CODEC, FieldData::obj, ByteBufCodecs.BOOL, FieldData::isMixin, ByteBufCodecs.BOOL, FieldData::isFinal, FieldData::new);
}
