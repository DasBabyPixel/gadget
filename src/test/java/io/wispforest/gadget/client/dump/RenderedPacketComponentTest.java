package io.wispforest.gadget.client.dump;

import io.wispforest.gadget.dump.fake.GadgetWriteErrorPacket;
import io.wispforest.gadget.dump.read.DumpedPacket;
import net.minecraft.network.ConnectionProtocol;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RenderedPacketComponentTest {
    @Test
    void packetWriteErrorsRemainReadableInTreeDetails() {
        String exceptionText = "Write failed: Grüße – 世界";
        DumpedPacket packet = new DumpedPacket(true, ConnectionProtocol.PLAY,
            new GadgetWriteErrorPacket(7, exceptionText), null, 0, 1);

        assertTrue(packet.get(RenderedPacketComponent.KEY).details().contains(exceptionText));
    }
}