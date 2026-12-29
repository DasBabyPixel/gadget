package io.wispforest.gadget.client.config;

import io.wispforest.gadget.util.GadgetConfig;
import io.wispforest.gadget.util.GadgetConfigModel;
import io.wispforest.gadget.util.GadgetConfigModel.DumpSafetyMode;
import it.unimi.dsi.fastutil.objects.ObjectBooleanBiConsumer;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

import static io.wispforest.gadget.Gadget.CONFIG;
import static io.wispforest.gadget.util.GadgetConfigModel.DEFAULT;

public class GadgetConfigScreen {

    public static Screen build(@Nullable Screen parentScreen) {
        var builder = ConfigBuilder
                .create()
                .setParentScreen(parentScreen)
                .setTitle(Component.translatable("gadget.config.title"));

        var categoryGeneral = new Builder(builder, builder.getOrCreateCategory(Component.translatable("gadget.config.category.general")));

        categoryGeneral.addToggle("menuButtonEnabled", GadgetConfig::menuButtonEnabled, GadgetConfig::menuButtonEnabled, s -> s.menuButtonEnabled);
        categoryGeneral.addToggle("rightClickDump", GadgetConfig::rightClickDump, GadgetConfig::rightClickDump, s -> s.rightClickDump);
        categoryGeneral.addToggle("dropChunkData", GadgetConfig::dropChunkData, GadgetConfig::dropChunkData, s -> s.dropChunkData);
        categoryGeneral.addEntry(builder
                .entryBuilder()
                .startEnumSelector(Component.translatable("text.config.gadget.option.dumpSafety"), DumpSafetyMode.class, CONFIG.dumpSafety())
                .setTooltip(Component.translatable("text.config.gadget.option.dumpSafety.tooltip", DumpSafetyMode.ON_PAUSE.displayName(), DumpSafetyMode.ON_EXIT.displayName(), DumpSafetyMode.AFTER_EVERY_PACKET.displayName()))
                .setDefaultValue(DEFAULT.dumpSafety)
                .setEnumNameProvider(s -> ((DumpSafetyMode) s).displayName())
                .setSaveConsumer(CONFIG::dumpSafety)
                .build());
        categoryGeneral.addToggle("debugKeysInScreens", GadgetConfig::debugKeysInScreens, GadgetConfig::debugKeysInScreens, s -> s.debugKeysInScreens);
        categoryGeneral.addToggle("matrixStackDebugging", GadgetConfig::matrixStackDebugging, GadgetConfig::matrixStackDebugging, s -> s.matrixStackDebugging);
        categoryGeneral.addToggle("silenceStartupErrors", GadgetConfig::silenceStartupErrors, GadgetConfig::silenceStartupErrors, s -> s.silenceStartupErrors);
        categoryGeneral.addEntry(builder
                .entryBuilder()
                .startStrField(Component.translatable("text.config.gadget.option.vineflowerVersion"), CONFIG.vineflowerVersion())
                .setTooltip(Component.translatable("text.config.gadget.option.vineflowerVersion.tooltip"))
                .setDefaultValue(DEFAULT.vineflowerVersion)
                .setErrorSupplier(s -> !GadgetConfigModel.isVineflowerVersionValid(s) ? Optional.of(Component.translatable("gadget.config.general.vineflower_version.invalid")) : Optional.empty())
                .setSaveConsumer(CONFIG::vineflowerVersion)
                .build());
        categoryGeneral.addToggle("inspectClasses", GadgetConfig::inspectClasses, GadgetConfig::inspectClasses, s -> s.inspectClasses);
        categoryGeneral.addToggle("fullDecompilationContext", GadgetConfig::fullDecompilationContext, GadgetConfig::fullDecompilationContext, s -> s.fullDecompilationContext);

        categoryGeneral.addEntry(builder
                .entryBuilder()
                .startStrList(Component.translatable("text.config.gadget.option.hiddenFields"), CONFIG.hiddenFields())
                .setTooltip(Component.translatable("text.config.gadget.option.hiddenFields.tooltip"))
                .setDefaultValue(DEFAULT.hiddenFields)
                .setSaveConsumer(CONFIG::hiddenFields)
                .build());

        categoryGeneral.addEntry(builder
                .entryBuilder()
                .startSubCategory(Component.translatable("text.config.gadget.category.internalSettings"), List.of(createToggle(builder, "internalSettings.debugMatrixStackDebugging", s -> s
                        .internalSettings()
                        .debugMatrixStackDebugging(), (s, v) -> s
                        .internalSettings()
                        .debugMatrixStackDebugging(v), s -> s.internalSettings.debugMatrixStackDebugging), createToggle(builder, "internalSettings.dumpTRMappings", s -> s
                        .internalSettings()
                        .dumpTRMappings(), (s, v) -> s
                        .internalSettings()
                        .dumpTRMappings(v), s -> s.internalSettings.dumpTRMappings), createToggle(builder, "internalSettings.dumpFieldDataRequests", s -> s
                        .internalSettings()
                        .dumpFieldDataRequests(), (s, v) -> s
                        .internalSettings()
                        .dumpFieldDataRequests(v), s -> s.internalSettings.dumpFieldDataRequests)))
                .setTooltip(Component.translatable("text.config.gadget.category.internalSettings.tooltip", Component
                        .translatable("text.config.gadget.category.internalSettings.tooltip.1")
                        .withColor(TextColor.YELLOW), Component
                        .translatable("text.config.gadget.category.internalSettings.tooltip.2")
                        .withStyle(ChatFormatting.BOLD)
                        .withColor(TextColor.YELLOW)))
                .build());

        return builder.build();
    }

    private static AbstractConfigListEntry<?> createToggle(ConfigBuilder builder, String keyBase, O2B<GadgetConfig> get, ObjectBooleanBiConsumer<GadgetConfig> update, O2B<GadgetConfigModel> defaultVal) {
        return builder
                .entryBuilder()
                .startBooleanToggle(Component.translatable("text.config.gadget.option." + keyBase), get.test(CONFIG))
                .setTooltip(Component.translatable("text.config.gadget.option." + keyBase + ".tooltip"))
                .setDefaultValue(() -> defaultVal.test(DEFAULT))
                .setSaveConsumer(v -> update.accept(CONFIG, v.booleanValue()))
                .build();
    }

    private static class Builder {
        private final ConfigBuilder builder;
        private final ConfigCategory category;

        public Builder(ConfigBuilder builder, ConfigCategory category) {
            this.builder = builder;
            this.category = category;
        }

        public void addToggle(String keyBase, O2B<GadgetConfig> get, ObjectBooleanBiConsumer<GadgetConfig> update, O2B<GadgetConfigModel> defaultVal) {
            addEntry(createToggle(builder, keyBase, get, update, defaultVal));
        }

        public void addEntry(AbstractConfigListEntry<?> v) {
            category.addEntry(v);
        }
    }

    private interface O2B<K> {
        boolean test(K k);
    }
}
