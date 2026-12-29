package io.wispforest.gadget.desc;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record BytesFieldObject(String bufferClass, byte[] data) implements FieldObject {
    public static final StreamCodec<ByteBuf, BytesFieldObject> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, BytesFieldObject::bufferClass, ByteBufCodecs.BYTE_ARRAY, BytesFieldObject::data, BytesFieldObject::new);

    public String text() {
        return bufferClass.substring(bufferClass.lastIndexOf('.') + 1)
            + ", "
            + data.length
            + " byte"
            + (data.length != 1 ? "s" : "");
    }

    @Override
    public Type type() {
        return Type.BYTES;
    }

    @Override
    public int color() {
        return 0x00FF00;
    }
}