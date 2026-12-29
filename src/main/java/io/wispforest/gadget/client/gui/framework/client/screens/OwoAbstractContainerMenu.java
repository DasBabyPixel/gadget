package io.wispforest.gadget.client.gui.framework.client.screens;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public interface OwoAbstractContainerMenu {
    /**
     * Create a new property on this menu. This property can be updated serverside
     * and will automatically synchronize to the client - think {@link net.minecraft.world.inventory.ContainerData}
     * but without being restricted to integers
     *
     * @param clazz   The class of the property's value
     * @param endec   The endec to use for (de-)serializing the value of this property over the network
     * @param initial The value with which to initialize the property
     * @return The created property
     */
    default <T> SyncedProperty<T> createProperty(String channel, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec, T initial) {
        throw new UnsupportedOperationException("Implemented in AbstractContainerMenuMixin");
    }

    /**
     * Register a serverbound message, or local packet if you will, onto this
     * menu. This needs to be called during initialization of the menu,
     * after which you can send messages to the server by invoking {@link #sendMessage(Record)}
     * with the message you want to send
     *
     * @param messageClass The class of message to send, must be a record - much like
     *                     packets in an {@link io.wispforest.owo.network.OwoNetChannel}
     * @param endec        The endec to use for (de-)serializing messages sent over the network
     * @param handler      The handler to execute when a message of the given class is
     *                     received on the server
     */
    default <R extends Record> void addServerboundMessage(String channel, StreamCodec<? super RegistryFriendlyByteBuf, R> streamCodec, Consumer<R> handler) {
        throw new UnsupportedOperationException("Implemented in AbstractContainerMenuMixin");
    }

    /**
     * Register a clientbound message, or local packet if you will, onto this
     * menu. This needs to be called during initialization of the menu,
     * after which you can send messages to the client by invoking {@link #sendMessage(Record)}
     * with the message you want to send
     *
     * @param messageClass The class of message to send, must be a record - much like
     *                     packets in an {@link io.wispforest.owo.network.OwoNetChannel}
     * @param endec        The endec to use for (de-)serializing messages sent over the network
     * @param handler      The handler to execute when a message of the given class is
     *                     received on the client
     */
    default <R extends Record> void addClientboundMessage(String channel, StreamCodec<? super RegistryFriendlyByteBuf, R> streamCodec, Consumer<R> handler) {
        throw new UnsupportedOperationException("Implemented in AbstractContainerMenuMixin");
    }

    /**
     * Send the given message. This message must have been previously
     * registered through a call to {@link #addServerboundMessage(Class, Endec, Consumer)}
     * or {@link #addClientboundMessage(Class, Endec, Consumer)} - this also dictates where
     * the message will be sent to
     */
    default <R extends Record> void sendMessage(String channel, @NotNull R message) {
        throw new UnsupportedOperationException("Implemented in AbstractContainerMenuMixin");
    }

    /**
     * @return The player this menu is attached to
     */
    default Player player() {
        throw new UnsupportedOperationException("Implemented in AbstractContainerMenuMixin");
    }
}
