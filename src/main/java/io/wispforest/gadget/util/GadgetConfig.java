package io.wispforest.gadget.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import io.wispforest.gadget.Gadget;
import io.wispforest.gadget.decompile.VineflowerVersions;
import io.wispforest.gadget.util.GadgetConfigModel.DumpSafetyMode;
import io.wispforest.gadget.util.GadgetConfigModel.InternalSettings;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class GadgetConfig {
    private final GadgetConfigModel storage = new GadgetConfigModel();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private transient Path configFile;
    private transient List<Consumer<List<String>>> hiddenFieldsListeners = new CopyOnWriteArrayList<>();

    public static GadgetConfig createAndLoad() {
        return load(FabricLoader.getInstance().getConfigDir().resolve("gadget.json"));
    }

    static GadgetConfig load(Path file) {
        GadgetConfig config = new GadgetConfig();

        if (Files.exists(file)) {
            try {
                GadgetConfig loaded = GSON.fromJson(Files.readString(file), GadgetConfig.class);
                if (loaded != null) config = loaded;
            } catch (IOException | JsonParseException e) {
                Gadget.LOGGER.error("Failed to load Gadget configuration", e);
            }
        }

        config.configFile = file;
        config.sanitize();
        if (!Files.exists(file)) config.save();
        return config;
    }

    private void sanitize() {
        if (storage.hiddenFields == null) storage.hiddenFields = new ArrayList<>();
        if (storage.internalSettings == null) storage.internalSettings = new InternalSettings();
        if (storage.dumpSafety == null) storage.dumpSafety = DumpSafetyMode.ON_EXIT;
        if (storage.vineflowerVersion == null || !GadgetConfigModel.isVineflowerVersionValid(storage.vineflowerVersion))
            storage.vineflowerVersion = VineflowerVersions.LATEST_REFERENCE;
        if (hiddenFieldsListeners == null) hiddenFieldsListeners = new CopyOnWriteArrayList<>();
    }

    public void save() {
        try {
            Path file = configFile != null ? configFile : FabricLoader
                    .getInstance()
                    .getConfigDir()
                    .resolve("gadget.json");
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(this));
        } catch (IOException e) {
            Gadget.LOGGER.error("Failed to save Gadget configuration", e);
        }
    }

    public void subscribeToHiddenFields(Consumer<List<String>> listener) {
        hiddenFieldsListeners.add(listener);
    }

    public boolean menuButtonEnabled() {
        return storage.menuButtonEnabled;
    }

    public void menuButtonEnabled(boolean value) {
        storage.menuButtonEnabled = value;
        save();
    }

    public boolean rightClickDump() {
        return storage.rightClickDump;
    }

    public void rightClickDump(boolean value) {
        storage.rightClickDump = value;
        save();
    }

    public boolean dropChunkData() {
        return storage.dropChunkData;
    }

    public void dropChunkData(boolean value) {
        storage.dropChunkData = value;
        save();
    }

    public DumpSafetyMode dumpSafety() {
        return storage.dumpSafety;
    }

    public void dumpSafety(DumpSafetyMode value) {
        storage.dumpSafety = value;
        save();
    }

    public boolean debugKeysInScreens() {
        return storage.debugKeysInScreens;
    }

    public void debugKeysInScreens(boolean value) {
        storage.debugKeysInScreens = value;
        save();
    }

    public boolean matrixStackDebugging() {
        return storage.matrixStackDebugging;
    }

    public void matrixStackDebugging(boolean value) {
        storage.matrixStackDebugging = value;
        save();
    }

    public boolean silenceStartupErrors() {
        return storage.silenceStartupErrors;
    }

    public void silenceStartupErrors(boolean value) {
        storage.silenceStartupErrors = value;
        save();
    }

    public String vineflowerVersion() {
        return storage.vineflowerVersion;
    }

    public void vineflowerVersion(String value) {
        if (value != null && GadgetConfigModel.isVineflowerVersionValid(value)) {
            storage.vineflowerVersion = value;
            save();
        }
    }

    public boolean inspectClasses() {
        return storage.inspectClasses;
    }

    public void inspectClasses(boolean value) {
        storage.inspectClasses = value;
        save();
    }

    public boolean fullDecompilationContext() {
        return storage.fullDecompilationContext;
    }

    public void fullDecompilationContext(boolean value) {
        storage.fullDecompilationContext = value;
        save();
    }

    public List<String> hiddenFields() {
        return List.copyOf(storage.hiddenFields);
    }

    public void hiddenFields(List<String> value) {
        storage.hiddenFields = new ArrayList<>(value);
        var updated = List.copyOf(storage.hiddenFields);
        hiddenFieldsListeners.forEach(listener -> listener.accept(updated));
        save();
    }

    public InternalSettingsWrapper internalSettings() {
        return new InternalSettingsWrapper();
    }

    public boolean errorCheckOwoUi() {
        return false;
    }

    public class InternalSettingsWrapper {
        public boolean debugMatrixStackDebugging() {
            return storage.internalSettings.debugMatrixStackDebugging;
        }

        public void debugMatrixStackDebugging(boolean v) {
            storage.internalSettings.debugMatrixStackDebugging = v;
            save();
        }

        public boolean dumpTRMappings() {
            return storage.internalSettings.dumpTRMappings;
        }

        public void dumpTRMappings(boolean v) {
            storage.internalSettings.dumpTRMappings = v;
            save();
        }

        public boolean dumpFieldDataRequests() {
            return storage.internalSettings.dumpFieldDataRequests;
        }

        public void dumpFieldDataRequests(boolean v) {
            storage.internalSettings.dumpFieldDataRequests = v;
            save();
        }
    }
}