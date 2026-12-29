package io.wispforest.gadget.util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GadgetConfigTest {
    @TempDir
    Path tempDir;

    @Test
    void loadsDefaultsValidatesValuesAndPersistsChanges() {
        Path configFile = tempDir.resolve("gadget.json");
        GadgetConfig config = GadgetConfig.load(configFile);

        assertTrue(Files.exists(configFile));
        assertTrue(config.menuButtonEnabled());
        assertEquals("LATEST", config.vineflowerVersion());
        assertTrue(GadgetConfigModel.isQuiltflowerVersionValid("LATEST"));
        assertFalse(GadgetConfigModel.isQuiltflowerVersionValid("not-a-version"));

        AtomicReference<List<String>> hiddenFieldsChange = new AtomicReference<>();
        config.subscribeToHiddenFields(hiddenFieldsChange::set);
        List<String> hiddenFields = List.of("example.Owner#secret", "example.Owner#cache");
        config.hiddenFields(hiddenFields);
        config.menuButtonEnabled(false);
        config.vineflowerVersion("not-a-version");

        assertEquals(hiddenFields, hiddenFieldsChange.get());
        assertEquals("LATEST", config.vineflowerVersion());

        GadgetConfig reloaded = GadgetConfig.load(configFile);
        assertFalse(reloaded.menuButtonEnabled());
        assertEquals(hiddenFields, reloaded.hiddenFields());
        assertNotNull(reloaded.internalSettings());
    }

    @Test
    void sanitizesNullAndUnsupportedPersistedValues() throws Exception {
        Path configFile = tempDir.resolve("gadget.json");
        Files.writeString(configFile, "{\"hiddenFields\":null,\"internalSettings\":null,\"dumpSafety\":null,\"quiltflowerVersion\":\"not-a-version\"}");

        GadgetConfig config = GadgetConfig.load(configFile);

        assertEquals(List.of(), config.hiddenFields());
        assertNotNull(config.internalSettings());
        assertEquals(GadgetConfigModel.DumpSafetyMode.ON_EXIT, config.dumpSafety());
        assertEquals("LATEST", config.vineflowerVersion());
    }
}