package io.wispforest.gadget.desc;

import io.netty.buffer.ByteBuf;
import io.wispforest.gadget.util.ThrowableUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ErrorFieldObject(String exceptionClass, String fullExceptionText) implements FieldObject {
    public static final StreamCodec<ByteBuf, ErrorFieldObject> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8,ErrorFieldObject::exceptionClass, ByteBufCodecs.STRING_UTF8, ErrorFieldObject::fullExceptionText, ErrorFieldObject::new);
    public static ErrorFieldObject fromException(Exception e) {
        return new ErrorFieldObject(e.getClass().getName(), ThrowableUtil.throwableToString(e));
    }

    @Override
    public Type type() {
        return Type.ERROR;
    }

    @Override
    public int color() {
        return 0xFF0000;
    }
}
