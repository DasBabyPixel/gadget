package io.wispforest.gadget.client.gui.framework.client.screens;

import io.wispforest.gadget.client.gui.framework.util.Observable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jetbrains.annotations.ApiStatus;

public class SyncedProperty<T> extends Observable<T> {
    private final int index;
    private final StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;
    private final AbstractContainerMenu owner;
    private boolean needsSync;

    @ApiStatus.Internal
    public SyncedProperty(int index, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec, T initial, AbstractContainerMenu owner) {
        super(initial);

        this.index = index;
        this.streamCodec = streamCodec;
        this.owner = owner;
    }

    public int index() {
        return index;
    }

    @ApiStatus.Internal
    public boolean needsSync() {
        return needsSync;
    }

    @ApiStatus.Internal
    public void write(RegistryFriendlyByteBuf buf) {
        needsSync = false;
        streamCodec.encode(buf, value);
    }

    @ApiStatus.Internal
    public void read(RegistryFriendlyByteBuf buf) {
        set(streamCodec.decode(buf));
    }

    @Override
    protected void notifyObservers(T value) {
        super.notifyObservers(value);

        this.needsSync = true;
    }

    public void markDirty() {
        notifyObservers(value);
    }
}
