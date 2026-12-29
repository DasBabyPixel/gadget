package io.wispforest.gadget.client.gui.framework.braid.widgets.sharedstate;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import io.netty.util.HashedWheelTimer;
import io.netty.util.Timeout;
import io.wispforest.gadget.Gadget;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

//global state isn't real it can't hurt you
@SuppressWarnings("unchecked")
public class SharedStateStorage {

    private static final Gson GSON = new GsonBuilder().create();
    private static final HashedWheelTimer TIMER = new HashedWheelTimer(r -> {
        var thread = new Thread(r);
        thread.setDaemon(true);
        return thread;
    });
    private static final Map<ShareableState, Entry<?>> ENTRIES = new HashMap<>();

    static {
        ClientLifecycleEvents.CLIENT_STOPPING.register((_) -> ENTRIES.values().forEach(Entry::save));
    }

    public static <T extends ShareableState> T persist(Identifier id, Codec<T> endec, Supplier<T> defaults) {
        var path = configPath(id);

        T result;
        if (!Files.exists(path)) {
            result = defaults.get();
        } else {
            try {
                var json = GSON.fromJson(Files.readString(path, StandardCharsets.UTF_8), JsonElement.class);
                result = endec.decode(JsonOps.INSTANCE, json).getOrThrow().getFirst();
            } catch (Exception e) {
                Gadget.LOGGER.warn("Failed to load SharedState {}, using defaults", id, e);
                result = defaults.get();
            }
        }

        var entry = new Entry<>(id, (Codec<ShareableState>) endec, result);
        ENTRIES.put(result, entry);
        result.addListener(entry::scheduleSave);
        return result;
    }

    public static <T extends ShareableState> T persist(String namespace, String path, Codec<T> endec, Supplier<T> defaults) {
        return persist(Identifier.fromNamespaceAndPath(namespace, path), endec, defaults);
    }

    public static Path configPath(Identifier id) {
        return FabricLoader
                .getInstance()
                .getConfigDir()
                .resolve("braid")
                .resolve("shared_state")
                .resolve(id.getNamespace())
                .resolve(id.getPath() + ".json5");
    }

    private static class Entry<T extends ShareableState> {

        private final Identifier id;
        private final Codec<T> endec;
        private final T instance;
        private Timeout pendingSave;

        private Entry(Identifier id, Codec<T> endec, T instance) {
            this.id = id;
            this.endec = endec;
            this.instance = instance;
        }

        private void scheduleSave() {
            if (this.pendingSave != null) this.pendingSave.cancel();
            this.pendingSave = TIMER.newTimeout(_ -> save(), 10, TimeUnit.SECONDS);
        }

        private void save() {
            var path = configPath(this.id);
            try {
                Files.createDirectories(path.getParent());
                var json = this.endec.encodeStart(JsonOps.INSTANCE, this.instance).getOrThrow();
                Files.writeString(path, GSON.toJson(json), StandardCharsets.UTF_8);
            } catch (IOException e) {
                Gadget.LOGGER.warn("Failed to save SharedState {}", this.id, e);
            }
        }
    }
}
