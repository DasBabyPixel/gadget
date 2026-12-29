package io.wispforest.gadget.util;

import io.wispforest.gadget.client.gui.framework.config.annotation.Config;
import io.wispforest.gadget.client.gui.framework.config.annotation.Hook;
import io.wispforest.gadget.client.gui.framework.config.annotation.Nest;
import io.wispforest.gadget.client.gui.framework.config.annotation.PredicateConstraint;
import io.wispforest.gadget.client.gui.framework.config.annotation.RestartRequired;
import io.wispforest.gadget.decompile.VineflowerVersions;
import net.fabricmc.loader.api.SemanticVersion;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

@Config(name = "gadget", wrapperName = "GadgetConfig")
public class GadgetConfigModel {
    public static final GadgetConfigModel DEFAULT = new GadgetConfigModel();
    public boolean menuButtonEnabled = true;
    public boolean rightClickDump = true;
    public boolean dropChunkData = false;
    public DumpSafetyMode dumpSafety = DumpSafetyMode.ON_EXIT;
    public boolean debugKeysInScreens = true;
    public boolean matrixStackDebugging = true;
    @RestartRequired
    public boolean silenceStartupErrors = true;
    @PredicateConstraint("isQuiltflowerVersionValid")
    public String vineflowerVersion = VineflowerVersions.LATEST_REFERENCE;
    public boolean inspectClasses = true;
    public boolean fullDecompilationContext = true;
    @Hook
    public List<String> hiddenFields = new ArrayList<>(List.of(
        "java.lang.Enum#name",

        "java.util.ArrayList#elementData",
        "java.util.ArrayList#size",
        "java.util.AbstractList#modCount",

        "java.util.AbstractMap#keySet",
        "java.util.AbstractMap#values",
        "java.util.EnumMap#entrySet",
        "java.util.EnumMap#size",
        "java.util.EnumMap#vals",
        "java.util.HashMap#table",
        "java.util.HashMap#size",
        "java.util.HashMap#modCount",
        "java.util.HashMap#loadFactor",
        "java.util.HashMap#threshold",
        "java.util.HashMap#entrySet",
        "java.util.HashMap$Node#hash",
        "java.util.HashMap$Node#next",
        "java.util.LinkedHashMap#accessOrder",
        "java.util.LinkedHashMap#head",
        "java.util.LinkedHashMap#tail",
        "java.util.LinkedHashMap$Entry#before",
        "java.util.LinkedHashMap$Entry#after",
        "java.util.IdentityHashMap#table",
        "java.util.IdentityHashMap#size",
        "java.util.IdentityHashMap#modCount",
        "java.util.IdentityHashMap#entrySet",
        "java.util.HashSet#map",
        "java.util.RegularEnumSet#elements",
        "java.util.EnumSet#elementType",
        "java.util.EnumSet#universe",

        "net.minecraft.class_2586#field_11866",
        "net.minecraft.class_2586#field_11865",
        "net.minecraft.class_2586#field_11864",

        "net.minecraft.class_1297#field_5961"
    ));
    @Nest
    public InternalSettings internalSettings = new InternalSettings();

    public static boolean isVineflowerVersionValid(String version) {
        if (version.equals("LATEST")) return true;
        if (!VineflowerVersions.versions().contains(version)) return false;

        try {
            var v = SemanticVersion.parse(version);
            return v.compareTo((Version) SemanticVersion.parse("1.9.0")) >= 0;
        } catch (VersionParsingException e) {
            return false;
        }
    }

    public static class InternalSettings {
        public boolean debugMatrixStackDebugging = false;
        public boolean dumpTRMappings = false;
        public boolean dumpFieldDataRequests = false;
    }

    public enum DumpSafetyMode {
        ON_PAUSE(Component.translatable("text.config.gadget.enum.dumpSafetyMode.on_pause"), false, false), ON_EXIT(Component.translatable("text.config.gadget.enum.dumpSafetyMode.on_exit"), true, false), AFTER_EVERY_PACKET(Component.translatable("text.config.gadget.enum.dumpSafetyMode.after_every_packet"), true, true);

        private final Component displayName;

        private final boolean createExitHook;
        private final boolean flushAfterWrite;

        DumpSafetyMode(Component displayName, boolean createExitHook, boolean flushAfterWrite) {
            this.displayName = displayName;
            this.createExitHook = createExitHook;
            this.flushAfterWrite = flushAfterWrite;
        }

        public Component displayName() {
            return displayName;
        }

        public boolean createExitHook() {
            return createExitHook;
        }

        public boolean flushAfterWrite() {
            return flushAfterWrite;
        }
    }
}
