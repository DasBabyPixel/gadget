package io.wispforest.gadget.client.dump;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PacketTreeModelTest {
    @Test
    void packetDetailsAreCollapsedAndLoadedOnlyOnceOnExpansion() {
        PacketTreeModel tree = new PacketTreeModel();
        AtomicInteger detailLoads = new AtomicInteger();
        PacketTreeModel.Node packet = PacketTreeModel.Node.lazy("Packet", () -> {
            detailLoads.incrementAndGet();
            return List.of(PacketTreeModel.Node.leaf("field = value"), PacketTreeModel.Node.leaf("other = 2"));
        });
        tree.setRoots(List.of(packet));

        assertEquals(1, tree.visibleRowCount());
        assertEquals(0, detailLoads.get());
        assertEquals("Packet", tree.visibleRows(0, 1).getFirst().node().label());

        packet.toggle();
        assertEquals(3, tree.visibleRowCount());
        assertEquals(1, detailLoads.get());
        assertEquals(1, tree.visibleRows(1, 1).getFirst().depth());

        packet.toggle();
        packet.toggle();
        assertEquals(3, tree.visibleRowCount());
        assertEquals(1, detailLoads.get());
    }

    @Test
    void visibleRowsSupportScrollingAndCollapsedRoots() {
        PacketTreeModel tree = new PacketTreeModel();
        tree.setRoots(List.of(PacketTreeModel.Node.leaf("one"), PacketTreeModel.Node.leaf("two"),
            PacketTreeModel.Node.leaf("three")));

        assertEquals("two", tree.visibleRows(1, 1).getFirst().node().label());
        assertEquals(1, tree.visibleRows(2, 8).size());
        assertEquals(0, tree.visibleRows(3, 8).size());
    }

    @Test
    void indentedDetailsBecomeNestedTreeRows() {
        PacketTreeModel tree = new PacketTreeModel();
        tree.setRoots(PacketTreeModel.fromIndentedLines(List.of("packet", "  field", "    nested", "sibling")));

        assertEquals(2, tree.visibleRowCount());
        PacketTreeModel.Node packet = tree.visibleRows(0, 1).getFirst().node();
        packet.toggle();
        assertEquals("field", tree.visibleRows(1, 1).getFirst().node().label());
        assertEquals(1, tree.visibleRows(1, 1).getFirst().depth());

        PacketTreeModel.Node field = tree.visibleRows(1, 1).getFirst().node();
        field.toggle();
        assertEquals("nested", tree.visibleRows(2, 1).getFirst().node().label());
        assertEquals(2, tree.visibleRows(2, 1).getFirst().depth());
        assertEquals("sibling", tree.visibleRows(3, 1).getFirst().node().label());
    }

    @Test
    void asynchronousRootShowsLoadingWithoutRenderingOnExpansionClick() {
        PacketTreeModel tree = new PacketTreeModel();
        AtomicInteger detailLoads = new AtomicInteger();
        PacketTreeModel.Node packet = PacketTreeModel.Node.asynchronous("Packet", () -> {
            detailLoads.incrementAndGet();
            return List.of(PacketTreeModel.Node.leaf("field"));
        });
        tree.setRoots(List.of(packet));

        assertTrue(packet.beginAsyncExpansion());
        assertTrue(packet.loading());
        assertEquals(0, detailLoads.get());
        assertFalse(packet.beginAsyncExpansion());
        assertEquals(List.of("field"), packet.loadAsyncChildren().stream().map(PacketTreeModel.Node::label).toList());
        packet.completeAsyncExpansion(List.of(PacketTreeModel.Node.leaf("field")));

        assertFalse(packet.loading());
        assertEquals(2, tree.visibleRowCount());
        assertEquals(1, detailLoads.get());
    }
}