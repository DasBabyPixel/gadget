package io.wispforest.gadget.network.packet.s2c;

import io.netty.buffer.ByteBuf;
import io.wispforest.gadget.Gadget;
import io.wispforest.gadget.network.FieldData;
import io.wispforest.gadget.network.InspectionTarget;
import io.wispforest.gadget.path.ObjectPath;
import io.wispforest.gadget.path.PathStep;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.HashMap;
import java.util.Map;

public record FieldDataResponseS2CPacket(InspectionTarget target, ObjectPath path,
                                         Map<PathStep, FieldData> fields) implements CustomPacketPayload {
    public static final Type<FieldDataResponseS2CPacket> TYPE = new Type<>(Gadget.id("field_data_response"));
    public static final StreamCodec<ByteBuf, FieldDataResponseS2CPacket> STREAM_CODEC = StreamCodec.composite(InspectionTarget.STREAM_CODEC, FieldDataResponseS2CPacket::target, ObjectPath.STREAM_CODEC, FieldDataResponseS2CPacket::path, ByteBufCodecs.map(HashMap::new, PathStep.STREAM_CODEC, FieldData.STREAM_CODEC), FieldDataResponseS2CPacket::fields, FieldDataResponseS2CPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
