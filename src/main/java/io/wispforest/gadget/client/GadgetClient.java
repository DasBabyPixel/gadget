package io.wispforest.gadget.client;

import io.wispforest.gadget.Gadget;
import io.wispforest.gadget.client.command.ChatLogCommand;
import io.wispforest.gadget.client.dump.ClientPacketDumper;
import io.wispforest.gadget.client.dump.handler.ClientPacketHandlers;
import io.wispforest.gadget.client.field.FieldDataScreen;
import io.wispforest.gadget.client.field.RemoteFieldDataSource;
import io.wispforest.gadget.client.gui.ContextMenuScreens;
import io.wispforest.gadget.client.gui.GadgetScreen;
import io.wispforest.gadget.client.gui.framework.ui.component.UIComponents;
import io.wispforest.gadget.client.gui.framework.ui.container.UIContainers;
import io.wispforest.gadget.client.gui.framework.ui.core.Insets;
import io.wispforest.gadget.client.gui.framework.ui.core.Positioning;
import io.wispforest.gadget.client.gui.framework.ui.core.Sizing;
import io.wispforest.gadget.client.gui.framework.ui.layers.Layer;
import io.wispforest.gadget.client.gui.framework.ui.layers.Layers;
import io.wispforest.gadget.client.gui.framework.ui.parsing.UIModelLoader;
import io.wispforest.gadget.client.gui.framework.ui.util.NinePatchTexture;
import io.wispforest.gadget.client.log.ChatLogAppender;
import io.wispforest.gadget.client.nbt.StackComponentDataScreen;
import io.wispforest.gadget.client.resource.ViewResourcesScreen;
import io.wispforest.gadget.mixin.client.AbstractContainerScreenAccessor;
import io.wispforest.gadget.network.BlockEntityTarget;
import io.wispforest.gadget.network.EntityTarget;
import io.wispforest.gadget.network.GadgetNetworking;
import io.wispforest.gadget.network.InspectionTarget;
import io.wispforest.gadget.network.packet.c2s.OpenFieldDataScreenC2SPacket;
import io.wispforest.gadget.network.packet.c2s.RequestResourceC2SPacket;
import io.wispforest.gadget.network.packet.s2c.FieldDataErrorS2CPacket;
import io.wispforest.gadget.network.packet.s2c.FieldDataResponseS2CPacket;
import io.wispforest.gadget.network.packet.s2c.OpenFieldDataScreenS2CPacket;
import io.wispforest.gadget.network.packet.s2c.ResourceDataS2CPacket;
import io.wispforest.gadget.network.packet.s2c.ResourceListS2CPacket;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;

import java.io.ByteArrayInputStream;
import java.util.List;

public class GadgetClient implements ClientModInitializer {
    public static final KeyMapping INSPECT_KEY = new KeyMapping("key.gadget.inspect", GLFW.GLFW_KEY_I, KeyMapping.Category.MISC);
    public static final KeyMapping DUMP_KEY = new KeyMapping("key.gadget.dump", GLFW.GLFW_KEY_K, KeyMapping.Category.MISC);

    @Override
    public void onInitializeClient() {
        KeyMappingHelper.registerKeyMapping(INSPECT_KEY);
        KeyMappingHelper.registerKeyMapping(DUMP_KEY);

        ClientPacketHandlers.init();
        GadgetClientNetworking.init();
        ServerData.init();
        ContextMenuScreens.init();
        ChatLogAppender.init();
        var clientResources = ResourceLoader.get(PackType.CLIENT_RESOURCES);
        clientResources.registerReloadListener(Gadget.id("nine_patch_metadata"), new NinePatchTexture.MetadataLoader());
        clientResources.registerReloadListener(Gadget.id("ui_model_loader"), new UIModelLoader());

        GadgetNetworking.CHANNEL.registerClientbound(OpenFieldDataScreenS2CPacket.TYPE, (packet, access) -> {
            access.runtime().gui.setScreen(new FieldDataScreen(packet.target(), false, true, packet.rootData(), packet.rootChildren()));
        });

        GadgetNetworking.CHANNEL.registerClientbound(FieldDataResponseS2CPacket.TYPE, (packet, access) -> {
            if (access.runtime().gui.screen() instanceof FieldDataScreen gui && gui
                    .target()
                    .equals(packet.target()) && gui.dataSource() instanceof RemoteFieldDataSource remote) {
                remote.acceptPacket(packet);
            }
        });

        GadgetNetworking.CHANNEL.registerClientbound(FieldDataErrorS2CPacket.TYPE, (packet, access) -> {
            if (access.runtime().gui.screen() instanceof FieldDataScreen gui && gui
                    .target()
                    .equals(packet.target()) && gui.dataSource() instanceof RemoteFieldDataSource remote) {
                remote.acceptPacket(packet);
            }
        });

        GadgetNetworking.CHANNEL.registerClientbound(ResourceListS2CPacket.TYPE, (packet, access) -> {
            var screen = new ViewResourcesScreen(access.runtime().gui.screen(), packet.resources());

            screen.resRequester((id, idx) -> GadgetNetworking.CHANNEL
                    .clientHandle()
                    .send(new RequestResourceC2SPacket(id, idx)));

            access.runtime().gui.setScreen(screen);
        });

        GadgetNetworking.CHANNEL.registerClientbound(ResourceDataS2CPacket.TYPE, (packet, access) -> {
            if (!(access.runtime().gui.screen() instanceof ViewResourcesScreen screen)) return;

            screen.openFile(packet.id(), () -> new ByteArrayInputStream(packet.data()));
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!INSPECT_KEY.consumeClick()) return;

            InspectionTarget target;

            if (!client.options.getCameraType().isFirstPerson() && client.player != null) {
                target = new EntityTarget(client.player.getId());
            } else {
                Entity camera = client.getCameraEntity();
                if (camera == null) camera = client.player;

                HitResult hitResult = raycast(camera, client.getDeltaTracker().getGameTimeDeltaPartialTick(false));

                if (hitResult == null) return;

                if (hitResult instanceof EntityHitResult ehr) {
                    target = new EntityTarget(ehr.getEntity().getId());
                } else {
                    BlockPos blockPos = hitResult instanceof BlockHitResult blockHitResult ? blockHitResult.getBlockPos() : BlockPos.containing(hitResult.getLocation());

                    target = new BlockEntityTarget(blockPos);
                }
            }

            if (!GadgetNetworking.CHANNEL.clientHandle().canSend(OpenFieldDataScreenC2SPacket.TYPE)) {
                if (target.resolve(client.level) == null) {
                    client.player.sendSystemMessage(Component.translatable("message.gadget.fail.notfound"));
                    return;
                }

                client.gui.setScreen(new FieldDataScreen(target, true, false, null, null));
            } else {
                GadgetNetworking.CHANNEL.clientHandle().send(new OpenFieldDataScreenC2SPacket(target));
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!DUMP_KEY.consumeClick()) return;

            if (ClientPacketDumper.isDumping()) {
                ClientPacketDumper.stop();
            } else {
                ClientPacketDumper.start(true);
            }
        });

        List<String> alignToButtons = List.of("menu.multiplayer", "menu.shareToLan", "menu.playerReporting");

        Layers.add(UIContainers::verticalFlow, instance -> {
            if (!Gadget.CONFIG.menuButtonEnabled()) return;

            instance.adapter.rootComponent.child(UIComponents
                    .button(Component
                            .translatable("text.gadget.menu_button")
                            .withStyle(ChatFormatting.BOLD)
                            .withColor(TextColor.fromRgb(0x0096FF)), _ -> Minecraft.getInstance().gui.setScreen(new GadgetScreen(instance.screen)))
                    .<Button>configure(button -> {
                        button.margins(Insets.left(4)).sizing(Sizing.fixed(20));
//                        instance.alignComponentToWidget(widget -> {
//                            if (!(widget instanceof Button daButton)) return false;
//                            return daButton
//                                    .getMessage()
//                                    .getContents() instanceof TranslatableContents translatable && alignToButtons.contains(translatable.getKey());
//                        }, Layer.Instance.AnchorSide.RIGHT, 0, button);
                        instance.addLayoutUpdater(() -> {
                            var anchor = instance.queryWidget(widget -> {
                                if (!(widget instanceof Button daButton)) return false;
                                return daButton
                                        .getMessage()
                                        .getContents() instanceof TranslatableContents translatable && alignToButtons.contains(translatable.getKey());
                            });

                            if (anchor == null) {
                                button.positioning(Positioning.absolute(0, 0));
                                return;
                            }

                            int x = anchor.getX() + anchor.getWidth();
                            int y = anchor.getY();
                            while (true) {
                                int candidateX = x + 4; // left margin
                                var occupied = instance.queryWidget(widget -> widget.visible && widget.getX() < candidateX + 20 && widget.getX() + widget.getWidth() > candidateX && widget.getY() < y + 20 && widget.getY() + widget.getHeight() > y);
                                if (occupied == null) break;
                                x = occupied.getX() + occupied.getWidth();
                            }

                            if (x + 4 + 20 > instance.screen.width) {
                                button.positioning(Positioning.absolute(0, 0));
                            } else {
                                button.positioning(Positioning.absolute(x, y));
                            }
                        });
                    }));
        }, PauseScreen.class);

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof AbstractContainerScreen<?> handled)
                ScreenKeyboardEvents.allowKeyPress(screen).register((screen1, input) -> {
                    if (!INSPECT_KEY.matches(input)) return true;

                    double mouseX = client.mouseHandler.xpos() * (double) client
                            .getWindow()
                            .getGuiScaledWidth() / (double) client.getWindow().getScreenWidth();
                    double mouseY = client.mouseHandler.ypos() * (double) client
                            .getWindow()
                            .getGuiScaledHeight() / (double) client.getWindow().getScreenHeight();
                    var slot = ((AbstractContainerScreenAccessor) handled).callGetHoveredSlot(mouseX, mouseY);

                    if (slot == null) return true;
                    if (slot instanceof CreativeModeInventoryScreen.CustomCreativeSlot) return true;
                    if (slot.getItem().isEmpty()) return true;

                    client.gui.setScreen(new StackComponentDataScreen(handled, slot));

                    return false;
                });
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            ChatLogCommand.register(dispatcher);
        });

        for (EntrypointContainer<GadgetClientEntrypoint> container : FabricLoader
                .getInstance()
                .getEntrypointContainers(GadgetClientEntrypoint.KEY, GadgetClientEntrypoint.class)) {
            try {
                container.getEntrypoint().onGadgetClientInit();
            } catch (Exception e) {
                Gadget.LOGGER.error("{}'s `gadget:client_init` entrypoint handler threw an exception", container
                        .getProvider()
                        .getMetadata()
                        .getId(), e);
            }
        }
    }

    // 100% not stolen from owo-whats-this
    // https://github.com/wisp-forest/owo-whats-this/blob/master/src/main/java/io/wispforest/owowhatsthis/OwoWhatsThis.java#L155-L171.
    public static HitResult raycast(Entity entity, float tickDelta) {
        var blockTarget = entity.pick(5, tickDelta, false);

        var maxReach = entity.getViewVector(tickDelta).scale(5);
        var entityTarget = ProjectileUtil.getEntityHitResult(entity, entity.getEyePosition(), entity
                .getEyePosition()
                .add(maxReach), entity.getBoundingBox().expandTowards(maxReach), candidate -> true, 5 * 5);

        return entityTarget != null && entityTarget.distanceTo(entity) < blockTarget.distanceTo(entity) ? entityTarget : blockTarget;
    }
}
