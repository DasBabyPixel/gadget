package io.wispforest.gadget.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public sealed interface InspectionTarget permits BlockEntityTarget, EntityTarget {
    StreamCodec<ByteBuf, InspectionTarget> STREAM_CODEC = Type.STREAM_CODEC.dispatch(InspectionTarget::type, Type::codec);

    @Nullable Object resolve(Level w);

    Type type();

    enum Type {
        BLOCK_ENTITY(BlockEntityTarget.STREAM_CODEC), ENTITY(EntityTarget.STREAM_CODEC);

        private static final Type[] VALUES = values();
        public static final StreamCodec<ByteBuf, Type> STREAM_CODEC = ByteBufCodecs.BYTE.map(t -> VALUES[t], type -> (byte) type.ordinal());

        private final StreamCodec<ByteBuf, ? extends InspectionTarget> codec;

        Type(StreamCodec<ByteBuf, ? extends InspectionTarget> codec) {
            this.codec = codec;
        }

        public StreamCodec<ByteBuf, ? extends InspectionTarget> codec() {
            return codec;
        }
    }
}
