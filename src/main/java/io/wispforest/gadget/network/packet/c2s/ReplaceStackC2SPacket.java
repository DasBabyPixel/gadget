package io.wispforest.gadget.network.packet.c2s;

import io.wispforest.gadget.Gadget;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;

public record ReplaceStackC2SPacket(int slotId, ItemStack stack) implements CustomPacketPayload {
    public static final Type<ReplaceStackC2SPacket> TYPE = new Type<>(Gadget.id("replace_stack"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ReplaceStackC2SPacket> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, ReplaceStackC2SPacket::slotId, ItemStack.OPTIONAL_STREAM_CODEC, ReplaceStackC2SPacket::stack, ReplaceStackC2SPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
