package io.wispforest.gadget.desc.edit;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record PrimitiveEditData(PrimitiveEditType<?> type, String data) {
    public static final StreamCodec<ByteBuf, PrimitiveEditData> STREAM_CODEC = StreamCodec.composite(PrimitiveEditType.STREAM_CODEC, PrimitiveEditData::type, ByteBufCodecs.STRING_UTF8, PrimitiveEditData::data, PrimitiveEditData::new);
    @SuppressWarnings("unchecked")
    public static PrimitiveEditData forObject(Object o) {
        if (o == null)
            return null;

        var type = (PrimitiveEditType<Object>) PrimitiveEditTypes.getFor(o.getClass());

        if (type != null)
            return new PrimitiveEditData(type, type.toPacket(o));
        else
            return null;
    }

    public Object toObject() {
        if (data.equals("null")) {
            return null;
        }

        return type.fromPacket(data);
    }
}
