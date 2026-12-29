package io.wispforest.gadget.desc;

import io.netty.buffer.ByteBuf;
import io.wispforest.gadget.desc.edit.PrimitiveEditData;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Optional;

public record PrimitiveFieldObject(String contents, Optional<PrimitiveEditData> editData) implements FieldObject {
    public static final StreamCodec<ByteBuf, PrimitiveFieldObject> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, PrimitiveFieldObject::contents, ByteBufCodecs.optional(PrimitiveEditData.STREAM_CODEC), PrimitiveFieldObject::editData, PrimitiveFieldObject::new);
    @Override
    public Type type() {
        return Type.PRIMITIVE;
    }

    @Override
    public int color() {
        return 0xFFFF00;
    }
}
