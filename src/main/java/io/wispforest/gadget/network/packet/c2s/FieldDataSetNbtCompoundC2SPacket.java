package io.wispforest.gadget.network.packet.c2s;

import io.netty.buffer.ByteBuf;
import io.wispforest.gadget.Gadget;
import io.wispforest.gadget.network.InspectionTarget;
import io.wispforest.gadget.path.ObjectPath;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record FieldDataSetNbtCompoundC2SPacket(InspectionTarget target, ObjectPath path,
                                               CompoundTag data) implements CustomPacketPayload {
    public static final Type<FieldDataSetNbtCompoundC2SPacket> TYPE = new Type<>(Gadget.id("field_data_set_nbt"));
    public static final StreamCodec<ByteBuf, FieldDataSetNbtCompoundC2SPacket> STREAM_CODEC = StreamCodec.composite(InspectionTarget.STREAM_CODEC, FieldDataSetNbtCompoundC2SPacket::target, ObjectPath.STREAM_CODEC, FieldDataSetNbtCompoundC2SPacket::path, ByteBufCodecs.COMPOUND_TAG, FieldDataSetNbtCompoundC2SPacket::data, FieldDataSetNbtCompoundC2SPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
