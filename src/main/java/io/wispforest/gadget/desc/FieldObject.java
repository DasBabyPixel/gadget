package io.wispforest.gadget.desc;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public sealed interface FieldObject permits BytesFieldObject, ComplexFieldObject, ErrorFieldObject, NbtCompoundFieldObject, PrimitiveFieldObject {
    StreamCodec<ByteBuf, FieldObject> STREAM_CODEC = Type.STREAM_CODEC.dispatch(FieldObject::type, Type::streamCodec);

    Type type();

    int color();

    enum Type {
        BYTES("bytes", BytesFieldObject.STREAM_CODEC), COMPLEX("complex", ComplexFieldObject.STREAM_CODEC), ERROR("error", ErrorFieldObject.STREAM_CODEC), NBT("nbt", NbtCompoundFieldObject.STREAM_CODEC), PRIMITIVE("primitive", PrimitiveFieldObject.STREAM_CODEC);
        private static final Type[] VALUES = values();
        public static final StreamCodec<ByteBuf, Type> STREAM_CODEC = ByteBufCodecs.BYTE.map(aByte -> VALUES[aByte], s -> (byte) s.ordinal());
        private final String type;
        private final StreamCodec<ByteBuf, ? extends FieldObject> streamCodec;

        Type(String type, StreamCodec<ByteBuf, ? extends FieldObject> streamCodec) {
            this.type = type;
            this.streamCodec = streamCodec;
        }

        public String type() {
            return type;
        }

        public StreamCodec<ByteBuf, ? extends FieldObject> streamCodec() {
            return streamCodec;
        }
    }
}
