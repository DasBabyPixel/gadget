package io.wispforest.gadget.client.gui.framework.client.screens;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.ApiStatus;

import java.util.function.Consumer;

@ApiStatus.Internal
public record ScreenhandlerMessageData<T>(int id, boolean clientbound, String channel, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec,
                                          Consumer<T> handler) {
}
