package io.wispforest.gadget.path;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public sealed interface PathStep permits FieldPathStep, IndexPathStep, MapPathStep {
    StreamCodec<ByteBuf, PathStep> STREAM_CODEC = Type.STREAM_CODEC.dispatch(PathStep::type, Type::streamCodec);
    Object follow(Object o);

    void set(Object o, Object to);

    Type type();

    enum Type {
        FIELD(FieldPathStep.STREAM_CODEC), INDEX(IndexPathStep.STREAM_CODEC), MAP(MapPathStep.STREAM_CODEC);

        private static final Type[] VALUES = values();
        public static final StreamCodec<ByteBuf, Type> STREAM_CODEC = ByteBufCodecs.BYTE.map(a -> VALUES[a], t -> (byte) t.ordinal());

        private final StreamCodec<ByteBuf, ? extends PathStep> streamCodec;

        Type(StreamCodec<ByteBuf, ? extends PathStep> streamCodec) {
            this.streamCodec = streamCodec;
        }

        public StreamCodec<ByteBuf, ? extends PathStep> streamCodec() {
            return streamCodec;
        }
    }
}
