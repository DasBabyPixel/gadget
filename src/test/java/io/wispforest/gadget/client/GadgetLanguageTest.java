package io.wispforest.gadget.client;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.minecraft.locale.Language;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GadgetLanguageTest {
    private static final Pattern STATIC_TRANSLATION = Pattern.compile(
        "Component\\.translatable\\s*\\(\\s*\"(text\\.gadget\\.[A-Za-z0-9_.]+)\"(?=\\s*(?:,|\\)))"
    );

    @Test
    void loadsVanillaGuiTranslations() throws IOException {
        Map<String, String> translations = new HashMap<>();
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream("assets/gadget/lang/en_us.json")) {
            assertNotNull(stream, "Gadget's vanilla English language file must be packaged");
            Language.loadFromJson(stream, translations::put);
        }

        List<String> screenKeys = List.of(
            "text.gadget.title",
            "text.gadget.open_other_dump",
            "text.gadget.inspect_resources",
            "text.gadget.inspect_server_data",
            "text.gadget.inspect_exported_classes",
            "text.gadget.inspect_all_classes",
            "text.gadget.open",
            "text.gadget.open_dump",
            "text.gadget.field_data",
            "text.gadget.client_view",
            "text.gadget.server_view",
            "text.gadget.search",
            "text.gadget.packet_dump",
            "text.gadget.stats",
            "text.gadget.export_button",
            "text.gadget.back",
            "text.gadget.inspect_classes",
            "text.gadget.class_source",
            "text.gadget.save_as_java",
            "text.gadget.save_as_class",
            "text.gadget.edit_stack_components"
        );
        for (String key : screenKeys) {
            assertNotNull(translations.get(key), "Missing translation for " + key);
            assertTrue(!translations.get(key).equals(key), "Raw translation key for " + key);
        }

        assertEquals("Open other dump", translations.get("text.gadget.open_other_dump"));
        assertEquals("Found %1$s packets", translations.get("text.gadget.export.gather_progress"));

        Path sourceRoot = Path.of("src/main/java/io/wispforest/gadget");
        try (Stream<Path> sourceFiles = Files.walk(sourceRoot)) {
            sourceFiles.filter(path -> path.toString().endsWith(".java"))
                .forEach(path -> {
                    try {
                        Matcher matcher = STATIC_TRANSLATION.matcher(Files.readString(path));
                        while (matcher.find()) {
                            assertNotNull(translations.get(matcher.group(1)),
                                "Missing translation for " + matcher.group(1) + " in " + path);
                        }
                    } catch (IOException e) {
                        throw new AssertionError("Failed to read " + path, e);
                    }
                });
        }
    }
}