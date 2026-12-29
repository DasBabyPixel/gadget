package io.wispforest.gadget.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public record BlockEntityTarget(BlockPos pos) implements InspectionTarget {
    public static final StreamCodec<ByteBuf, BlockEntityTarget> STREAM_CODEC = BlockPos.STREAM_CODEC.map(BlockEntityTarget::new, BlockEntityTarget::pos);
    @Override
    public @Nullable Object resolve(Level w) {
        return w.getBlockEntity(pos);
    }

    @Override
    public Type type() {
        return Type.BLOCK_ENTITY;
    }
}
