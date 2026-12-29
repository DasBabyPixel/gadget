package io.wispforest.gadget.desc;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ComplexFieldObject(String className, String tag, boolean isRepeat) implements FieldObject {
    public static final StreamCodec<ByteBuf, ComplexFieldObject> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, ComplexFieldObject::className, ByteBufCodecs.STRING_UTF8, ComplexFieldObject::tag, ByteBufCodecs.BOOL, ComplexFieldObject::isRepeat, ComplexFieldObject::new);
    public String text() {
        return className + tag;
    }

    @Override
    public Type type() {
        return Type.COMPLEX;
    }

    @Override
    public int color() {
        return 0x0000FF;
    }
}
