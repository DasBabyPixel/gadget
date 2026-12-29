package io.wispforest.gadget.desc;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record NbtCompoundFieldObject(CompoundTag data) implements FieldObject {
    public static final StreamCodec<ByteBuf, NbtCompoundFieldObject> STREAM_CODEC = ByteBufCodecs.COMPOUND_TAG.map(NbtCompoundFieldObject::new, NbtCompoundFieldObject::data);
    @Override
    public Type  type() {
        return Type.NBT;
    }

    @Override
    public int color() {
        return 0xFF0000;
    }
}
