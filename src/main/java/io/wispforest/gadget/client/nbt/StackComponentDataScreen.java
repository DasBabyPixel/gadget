package io.wispforest.gadget.client.nbt;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.serialization.DataResult;
import io.wispforest.gadget.client.ServerData;
import io.wispforest.gadget.client.gui.SidebarBuilder;
import io.wispforest.gadget.client.gui.framework.ui.base.BaseOwoScreen;
import io.wispforest.gadget.client.gui.framework.ui.component.UIComponents;
import io.wispforest.gadget.client.gui.framework.ui.container.FlowLayout;
import io.wispforest.gadget.client.gui.framework.ui.container.ScrollContainer;
import io.wispforest.gadget.client.gui.framework.ui.container.UIContainers;
import io.wispforest.gadget.client.gui.framework.ui.core.Color;
import io.wispforest.gadget.client.gui.framework.ui.core.CursorStyle;
import io.wispforest.gadget.client.gui.framework.ui.core.HorizontalAlignment;
import io.wispforest.gadget.client.gui.framework.ui.core.Insets;
import io.wispforest.gadget.client.gui.framework.ui.core.OwoUIAdapter;
import io.wispforest.gadget.client.gui.framework.ui.core.Positioning;
import io.wispforest.gadget.client.gui.framework.ui.core.Sizing;
import io.wispforest.gadget.client.gui.framework.ui.core.Surface;
import io.wispforest.gadget.client.gui.framework.ui.core.VerticalAlignment;
import io.wispforest.gadget.client.gui.framework.ui.util.UISounds;
import io.wispforest.gadget.client.gui.framework.util.Observable;
import io.wispforest.gadget.network.GadgetNetworking;
import io.wispforest.gadget.network.packet.c2s.ReplaceStackC2SPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class StackComponentDataScreen extends BaseOwoScreen<FlowLayout> {
    private final NbtDataIsland island;
    private final AbstractContainerScreen<?> parent;
    private final Observable<@Nullable String> currentEncodingError = Observable.of(null);

    public StackComponentDataScreen(AbstractContainerScreen<?> parent, Slot slot) {
        var stack = slot.getItem();
        Consumer<CompoundTag> reloader = null;

        var registries = Minecraft.getInstance().level.registryAccess();

        if (ServerData.canReplaceStacks()) {
            reloader = newNbt -> {
                DataResult<DataComponentPatch> result = DataComponentPatch.CODEC.parse(
                    registries.createSerializationContext(NbtOps.INSTANCE),
                    newNbt
                );

                result
                    .ifError(error -> {
                        currentEncodingError.set(error.message());
                    })
                    .ifSuccess(newChanges -> {
                        currentEncodingError.set(null);

                        ((PatchedDataComponentMap) stack.getComponents()).restorePatch(newChanges);
//                        stack.getItem().postProcessComponents(stack);

                        if (parent instanceof CreativeModeInventoryScreen) {
                            // Let it handle it.
                            return;
                        }

                        GadgetNetworking.CHANNEL.clientHandle().send(new ReplaceStackC2SPacket(slot.index, stack));
                    });
            };
        }

        CompoundTag tag = (CompoundTag) DataComponentPatch.CODEC.encodeStart(
            registries.createSerializationContext(NbtOps.INSTANCE),
            stack.getComponentsPatch()
        )
            .getOrThrow();

        if (tag == null) tag = new CompoundTag();

        this.parent = parent;
        this.island = new NbtDataIsland(tag, reloader);
    }

    @Override
    protected @NotNull OwoUIAdapter<FlowLayout> createAdapter() {
        return OwoUIAdapter.create(this, UIContainers::verticalFlow);
    }

    @Override
    protected void build(FlowLayout rootComponent) {
        rootComponent
            .horizontalAlignment(HorizontalAlignment.CENTER)
            .verticalAlignment(VerticalAlignment.CENTER)
            .surface(Surface.VANILLA_TRANSLUCENT);


        FlowLayout main = UIContainers.verticalFlow(Sizing.fill(100), Sizing.content());

        ScrollContainer<FlowLayout> scroll = UIContainers.verticalScroll(Sizing.fill(95), Sizing.fill(100), main)
            .scrollbar(ScrollContainer.Scrollbar.flat(Color.ofArgb(0xA0FFFFFF)));

        rootComponent.child(scroll.child(main));

        main
            .padding(Insets.of(15));

        main.child(island);

        FlowLayout sidebar = UIContainers.verticalFlow(Sizing.content(), Sizing.content());

        if (island.reloader != null) {
            var addButton = UIContainers.verticalFlow(Sizing.fixed(16), Sizing.fixed(16))
                .child(UIComponents.label(Component.literal("+"))
                    .verticalTextAlignment(VerticalAlignment.CENTER)
                    .horizontalTextAlignment(HorizontalAlignment.CENTER)
                    .positioning(Positioning.absolute(5, 4))
                    .cursorStyle(CursorStyle.HAND)
                );

            addButton
                .cursorStyle(CursorStyle.HAND);

            addButton.mouseEnter().subscribe(
                () -> addButton.surface(Surface.flat(0x80ffffff)));

            addButton.mouseLeave().subscribe(
                () -> addButton.surface(Surface.BLANK));

            addButton.mouseDown().subscribe((click, doubled) -> {
                if (click.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;

                UISounds.playInteractionSound();

                island.typeSelector(
                    (int) (addButton.x() + click.x()),
                    (int) (addButton.y() + click.y()),
                    type -> island.child(new KeyAdderWidget(island, NbtPath.EMPTY, type, unused -> true)));

                return true;
            });

            sidebar.child(addButton);
        }

        var infoButton = new SidebarBuilder.Button(Component
                .translatable("text.gadget.encode_status.success")
                .withColor(TextColor.GREEN), Component
                .translatable("text.gadget.encode_status.success.tooltip")
                .withColor(TextColor.GREEN));

        currentEncodingError.observe(error -> {
            if (error == null) {
                infoButton.icon(Component.translatable("text.gadget.encode_status.success").withColor(TextColor.GREEN));
                infoButton.tooltip(Component
                        .translatable("text.gadget.encode_status.success.tooltip")
                        .withColor(TextColor.GREEN));
            } else {
                infoButton.icon(Component
                        .translatable("text.gadget.encode_status.failure")
                        .withColor(TextColor.DARK_RED));
                infoButton.tooltip(Component
                        .translatable("text.gadget.encode_status.failure.tooltip", Component.literal(error))
                        .withColor(TextColor.DARK_RED));
            }
        });

        sidebar.child(infoButton);

        sidebar
            .positioning(Positioning.absolute(0, 0))
            .padding(Insets.of(5));

        rootComponent.child(sidebar);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}