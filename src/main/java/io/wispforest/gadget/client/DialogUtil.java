package io.wispforest.gadget.client;

import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.sdl.SDLDialog;
import org.lwjgl.sdl.SDLProperties;
import org.lwjgl.sdl.SDL_DialogFileCallback;
import org.lwjgl.sdl.SDL_DialogFileFilter;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.Pointer;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

public final class DialogUtil {
    private static final AtomicLong NEXT_DIALOG_ID = new AtomicLong();
    private static final ConcurrentHashMap<Long, PendingDialog> PENDING_DIALOGS = new ConcurrentHashMap<>();
    private static final SDL_DialogFileCallback FILE_DIALOG_CALLBACK = SDL_DialogFileCallback.create(DialogUtil::onDialogResult);

    private DialogUtil() {

    }

    public static void openFileDialog(String title, @Nullable String defaultPath, @Nullable List<String> patterns, @Nullable String filterDesc, boolean allowMultipleSelections, Consumer<@Nullable String> callback) {
        showFileDialog(SDLDialog.SDL_FILEDIALOG_OPENFILE, title, defaultPath, patterns, filterDesc, allowMultipleSelections, callback);
    }

    public static void saveFileDialog(String title, @Nullable String defaultPath, @Nullable List<String> patterns, @Nullable String filterDesc, Consumer<@Nullable String> callback) {
        showFileDialog(SDLDialog.SDL_FILEDIALOG_SAVEFILE, title, defaultPath, patterns, filterDesc, false, callback);
    }

    private static void showFileDialog(int type, String title, @Nullable String defaultPath, @Nullable List<String> patterns, @Nullable String filterDesc, boolean allowMultipleSelections, Consumer<@Nullable String> callback) {
        long id = NEXT_DIALOG_ID.incrementAndGet();
        PendingDialog dialog = new PendingDialog(callback);

        try {
            dialog.configure(type, title, defaultPath, patterns, filterDesc, allowMultipleSelections);
            PENDING_DIALOGS.put(id, dialog);
            SDLDialog.SDL_ShowFileDialogWithProperties(type, FILE_DIALOG_CALLBACK, id, dialog.properties);
        } catch (RuntimeException | Error exception) {
            PENDING_DIALOGS.remove(id, dialog);
            dialog.close();
            throw exception;
        }
    }

    private static void onDialogResult(long id, long fileList, int filter) {
        @Nullable String selected = null;

        if (fileList != 0L) {
            List<String> paths = new ArrayList<>();
            for (int i = 0; ; i++) {
                long path = MemoryUtil.memGetAddress(fileList + (long) i * Pointer.POINTER_SIZE);
                if (path == 0L) break;
                paths.add(MemoryUtil.memUTF8(path));
            }

            if (!paths.isEmpty()) selected = String.join("|", paths);
        }

        @Nullable String result = selected;
        Minecraft.getInstance().execute(() -> {
            PendingDialog dialog = PENDING_DIALOGS.remove(id);
            if (dialog == null) return;

            try {
                dialog.callback.accept(result);
            } finally {
                dialog.close();
            }
        });
    }

    private static final class PendingDialog {
        private final Consumer<@Nullable String> callback;
        private int properties;
        private @Nullable SDL_DialogFileFilter.Buffer filters;
        private @Nullable ByteBuffer filterName;
        private @Nullable ByteBuffer filterPattern;
        private boolean closed;

        private PendingDialog(Consumer<@Nullable String> callback) {
            this.callback = callback;
        }

        private void configure(int type, String title, @Nullable String defaultPath, @Nullable List<String> patterns, @Nullable String filterDesc, boolean allowMultipleSelections) {
            this.properties = SDLProperties.SDL_CreateProperties();
            if (this.properties == 0) throw new IllegalStateException("Could not create SDL file dialog properties");

            setPointer(SDLDialog.SDL_PROP_FILE_DIALOG_WINDOW_POINTER, Minecraft.getInstance().getWindow().handle());
            setString(SDLDialog.SDL_PROP_FILE_DIALOG_TITLE_STRING, title);
            if (defaultPath != null) setString(SDLDialog.SDL_PROP_FILE_DIALOG_LOCATION_STRING, defaultPath);
            if (type == SDLDialog.SDL_FILEDIALOG_OPENFILE) {
                setBoolean(SDLDialog.SDL_PROP_FILE_DIALOG_MANY_BOOLEAN, allowMultipleSelections);
            }

            if (patterns != null && !patterns.isEmpty()) {
                String pattern = patterns.stream()
                    .map(value -> value.startsWith("*.") ? value.substring(2) : value)
                    .collect(java.util.stream.Collectors.joining(";"));

                this.filterName = MemoryUtil.memUTF8(filterDesc == null ? "Files" : filterDesc);
                this.filterPattern = MemoryUtil.memUTF8(pattern);
                this.filters = SDL_DialogFileFilter.calloc(1);
                this.filters.get(0).set(this.filterName, this.filterPattern);

                setPointer(SDLDialog.SDL_PROP_FILE_DIALOG_FILTERS_POINTER, this.filters.address());
                setNumber(SDLDialog.SDL_PROP_FILE_DIALOG_NFILTERS_NUMBER, 1);
            }
        }

        private void setString(String name, String value) {
            if (!SDLProperties.SDL_SetStringProperty(this.properties, name, value)) {
                throw new IllegalStateException("Could not set SDL file dialog property " + name);
            }
        }

        private void setPointer(String name, long value) {
            if (!SDLProperties.SDL_SetPointerProperty(this.properties, name, value)) {
                throw new IllegalStateException("Could not set SDL file dialog property " + name);
            }
        }

        private void setNumber(String name, long value) {
            if (!SDLProperties.SDL_SetNumberProperty(this.properties, name, value)) {
                throw new IllegalStateException("Could not set SDL file dialog property " + name);
            }
        }

        private void setBoolean(String name, boolean value) {
            if (!SDLProperties.SDL_SetBooleanProperty(this.properties, name, value)) {
                throw new IllegalStateException("Could not set SDL file dialog property " + name);
            }
        }

        private void close() {
            if (this.closed) return;
            this.closed = true;

            if (this.properties != 0) SDLProperties.SDL_DestroyProperties(this.properties);
            if (this.filters != null) this.filters.free();
            if (this.filterName != null) MemoryUtil.memFree(this.filterName);
            if (this.filterPattern != null) MemoryUtil.memFree(this.filterPattern);
        }
    }
}
