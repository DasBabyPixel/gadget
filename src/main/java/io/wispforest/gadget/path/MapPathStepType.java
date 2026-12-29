package io.wispforest.gadget.path;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public sealed interface MapPathStepType permits EnumMapPathStepType, SimpleMapPathStepType {
    StreamCodec<ByteBuf, MapPathStepType> STREAM_CODEC = Type.STREAM_CODEC.dispatch(MapPathStepType::type, Type::streamCodec);
    static MapPathStepType getFor(Class<?> klass) {
        if (klass.isEnum())
            return new EnumMapPathStepType(klass);
        else
            return SimpleMapPathStepType.getFor(klass);
    }

    Object fromNetwork(String data);
    String toNetwork(Object obj);
    String toPretty(Object obj);

    Type type();

    enum Type {
        ENUM(EnumMapPathStepType.STREAM_CODEC), SIMPLE(SimpleMapPathStepType.STREAM_CODEC);
        private static final Type[] VALUES = values();
        public static final StreamCodec<ByteBuf, Type> STREAM_CODEC = ByteBufCodecs.BYTE.map(a -> VALUES[a], t -> (byte) t.ordinal());
        private final StreamCodec<ByteBuf, ? extends MapPathStepType> streamCodec;

        Type(StreamCodec<ByteBuf, ? extends MapPathStepType> streamCodec) {
            this.streamCodec = streamCodec;
        }

        public StreamCodec<ByteBuf, ? extends MapPathStepType> streamCodec() {
            return streamCodec;
        }
    }
}
