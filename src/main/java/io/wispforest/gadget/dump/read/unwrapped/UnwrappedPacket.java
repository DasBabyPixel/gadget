package io.wispforest.gadget.dump.read.unwrapped;

import io.wispforest.gadget.client.gui.framework.ui.component.UIComponents;
import io.wispforest.gadget.client.gui.framework.ui.container.FlowLayout;
import io.wispforest.gadget.util.ErrorSink;
import io.wispforest.gadget.util.FormattedDumper;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;

/**
 * Represents a deserialized custom packet.
 */
public interface UnwrappedPacket {
    UnwrappedPacket NULL = new UnwrappedPacket() {
        @Override
        public void dumpAsPlainText(FormattedDumper out, int indent, ErrorSink errSink) {
        }

        @Override
        public void render(FlowLayout out, ErrorSink errSink) {
        }
    };

    default void gatherSearchText(StringBuilder out, ErrorSink errSink) {
    }

    default void dumpAsPlainText(FormattedDumper out, int indent, ErrorSink errSink) {
        out.write(indent, "! " + getClass().getName() + " doesn't support plain-text dumps.");
    }

    @Environment(EnvType.CLIENT)
    default void render(FlowLayout out, ErrorSink errSink) {
        out.child(UIComponents.label(Component
                .translatable("text.gadget.deserialized_packet_no_render", getClass().getName())
                .withColor(TextColor.RED)));
    }
}
