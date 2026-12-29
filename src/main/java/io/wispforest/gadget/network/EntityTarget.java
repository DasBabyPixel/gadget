package io.wispforest.gadget.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public record EntityTarget(int networkId) implements InspectionTarget {
    public static final StreamCodec<ByteBuf, EntityTarget> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(EntityTarget::new, EntityTarget::networkId);
    @Override
    public @Nullable Object resolve(Level w) {
        return w.getEntity(networkId);
    }

    @Override
    public Type type() {
        return Type.ENTITY;
    }
}
