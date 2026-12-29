package io.wispforest.gadget.client.dump;

import io.wispforest.gadget.dump.read.unwrapped.UnwrappedPacket;
import io.wispforest.gadget.util.ErrorSink;
import io.wispforest.gadget.util.FormattedDumper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UnwrappedPacketEncodingTest {
    @Test
    void defaultRenderingPreservesUtf8Text() {
        UnwrappedPacket packet = new UnwrappedPacket() {
            @Override
            public void dumpAsPlainText(FormattedDumper out, int indent, ErrorSink errSink) {
                out.write(indent, "Grüße – 世界");
            }
        };
        List<Component> rendered = new ArrayList<>();
        List<Throwable> errors = new ArrayList<>();

        packet.render(rendered::add, errors::add);

        assertEquals("Grüße – 世界", rendered.getFirst().getString().stripTrailing());
        assertTrue(errors.isEmpty());
    }
}