package io.wispforest.gadget.network.packet.c2s;

import io.netty.buffer.ByteBuf;
import io.wispforest.gadget.Gadget;
import io.wispforest.gadget.network.InspectionTarget;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record OpenFieldDataScreenC2SPacket(InspectionTarget target) implements CustomPacketPayload {
    public static final Type<OpenFieldDataScreenC2SPacket> TYPE = new Type<>(Gadget.id("open_field_data_screen"));
    public static final StreamCodec<ByteBuf, OpenFieldDataScreenC2SPacket> STREAM_CODEC = InspectionTarget.STREAM_CODEC.map(OpenFieldDataScreenC2SPacket::new, OpenFieldDataScreenC2SPacket::target);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
