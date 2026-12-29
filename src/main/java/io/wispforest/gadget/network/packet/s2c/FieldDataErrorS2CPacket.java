package io.wispforest.gadget.network.packet.s2c;

import io.wispforest.gadget.Gadget;
import io.wispforest.gadget.network.InspectionTarget;
import io.wispforest.gadget.path.ObjectPath;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record FieldDataErrorS2CPacket(InspectionTarget target, ObjectPath path,
                                      Component message) implements CustomPacketPayload {
    public static final Type<FieldDataErrorS2CPacket> TYPE = new Type<>(Gadget.id("field_data_error"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FieldDataErrorS2CPacket> STREAM_CODEC = StreamCodec.composite(InspectionTarget.STREAM_CODEC, FieldDataErrorS2CPacket::target, ObjectPath.STREAM_CODEC, FieldDataErrorS2CPacket::path, ComponentSerialization.STREAM_CODEC, FieldDataErrorS2CPacket::message, FieldDataErrorS2CPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
