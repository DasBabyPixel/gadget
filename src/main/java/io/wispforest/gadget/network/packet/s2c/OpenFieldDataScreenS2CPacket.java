package io.wispforest.gadget.network.packet.s2c;

import io.netty.buffer.ByteBuf;
import io.wispforest.gadget.Gadget;
import io.wispforest.gadget.network.FieldData;
import io.wispforest.gadget.network.InspectionTarget;
import io.wispforest.gadget.path.PathStep;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.HashMap;
import java.util.Map;

public record OpenFieldDataScreenS2CPacket(InspectionTarget target, FieldData rootData,
                                           Map<PathStep, FieldData> rootChildren) implements CustomPacketPayload {
    public static final Type<OpenFieldDataScreenS2CPacket> TYPE = new Type<>(Gadget.id("open_field_data"));
    public static final StreamCodec<ByteBuf, OpenFieldDataScreenS2CPacket> STREAM_CODEC = StreamCodec.composite(InspectionTarget.STREAM_CODEC, OpenFieldDataScreenS2CPacket::target, FieldData.STREAM_CODEC, OpenFieldDataScreenS2CPacket::rootData, ByteBufCodecs.map(HashMap::new, PathStep.STREAM_CODEC, FieldData.STREAM_CODEC), OpenFieldDataScreenS2CPacket::rootChildren, OpenFieldDataScreenS2CPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
