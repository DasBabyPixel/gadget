package io.wispforest.gadget.network.packet.c2s;

import io.netty.buffer.ByteBuf;
import io.wispforest.gadget.Gadget;
import io.wispforest.gadget.desc.edit.PrimitiveEditData;
import io.wispforest.gadget.network.InspectionTarget;
import io.wispforest.gadget.path.ObjectPath;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record FieldDataSetPrimitiveC2SPacket(InspectionTarget target, ObjectPath path,
                                             PrimitiveEditData data) implements CustomPacketPayload {
    public static final Type<FieldDataSetPrimitiveC2SPacket> TYPE = new Type<>(Gadget.id("field_data_set_primitive"));
    public static final StreamCodec<ByteBuf, FieldDataSetPrimitiveC2SPacket> STREAM_CODEC = StreamCodec.composite(InspectionTarget.STREAM_CODEC, FieldDataSetPrimitiveC2SPacket::target, ObjectPath.STREAM_CODEC, FieldDataSetPrimitiveC2SPacket::path, PrimitiveEditData.STREAM_CODEC, FieldDataSetPrimitiveC2SPacket::data, FieldDataSetPrimitiveC2SPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
