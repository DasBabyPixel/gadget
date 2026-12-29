package io.wispforest.gadget.network.packet.c2s;

import io.netty.buffer.ByteBuf;
import io.wispforest.gadget.Gadget;
import io.wispforest.gadget.network.InspectionTarget;
import io.wispforest.gadget.network.packet.s2c.FieldDataErrorS2CPacket;
import io.wispforest.gadget.path.ObjectPath;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record FieldDataRequestC2SPacket(InspectionTarget target, ObjectPath path, int from,
                                        int limit) implements CustomPacketPayload {
    public static final Type<FieldDataRequestC2SPacket> TYPE = new Type<>(Gadget.id("field_data_request"));
    public static final StreamCodec<ByteBuf, FieldDataRequestC2SPacket> STREAM_CODEC = StreamCodec.composite(InspectionTarget.STREAM_CODEC, FieldDataRequestC2SPacket::target, ObjectPath.STREAM_CODEC, FieldDataRequestC2SPacket::path, ByteBufCodecs.VAR_INT, FieldDataRequestC2SPacket::from, ByteBufCodecs.VAR_INT, FieldDataRequestC2SPacket::limit, FieldDataRequestC2SPacket::new);
    public FieldDataErrorS2CPacket replyWithError(Component message) {
        return new FieldDataErrorS2CPacket(target, path, message);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
