package io.wispforest.gadget;

import io.wispforest.gadget.dump.read.handler.PacketHandlers;
import io.wispforest.gadget.network.GadgetNetworking;
import io.wispforest.gadget.util.GadgetConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static io.wispforest.gadget.client.gui.framework.ops.TextOps.withColor;

public class Gadget implements ModInitializer {
    public static final String MODID = "gadget";
    public static final Logger LOGGER = LoggerFactory.getLogger("gadget");
    public static final GadgetConfig CONFIG = GadgetConfig.createAndLoad();
    public static final Component HEADER = Component
            .literal("[")
            .append(Component.literal("gadget").withColor(0x0096FF))
            .append("] ")
            .withColor(TextColor.GRAY);

    public static final boolean DEBUG = FabricLoader.getInstance().isDevelopmentEnvironment();

    public static final Component PREFIX = Component
            .empty()
            .withStyle(ChatFormatting.GRAY)
            .append(withColor("o", 0x3955e5))
            .append(withColor("ω", 0x13a6f0))
            .append(withColor("o", 0x3955e5))
            .append(Component.literal(" > ").withStyle(ChatFormatting.GRAY));

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }

    @Override
    public void onInitialize() {
        GadgetNetworking.init();
        PacketHandlers.init();

        for (EntrypointContainer<GadgetEntrypoint> container : FabricLoader.getInstance().getEntrypointContainers(GadgetEntrypoint.KEY, GadgetEntrypoint.class)) {
            try {
                container.getEntrypoint().onGadgetInit();
            } catch (Exception e) {
                LOGGER.error("{}'s `gadget:init` entrypoint handler threw an exception",
                    container.getProvider().getMetadata().getId(), e);
            }
        }
    }

    @ApiStatus.Internal
    public static void debugWarn(Logger logger, String message) {
        if (!DEBUG) return;
        logger.warn(message);
    }
}
