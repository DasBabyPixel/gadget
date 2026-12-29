package io.wispforest.gadget.client.dump;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

final class PacketTreeModel {
    private List<Node> roots = List.of();

    void setRoots(List<Node> roots) {
        this.roots = List.copyOf(roots);
    }

    int visibleRowCount() {
        int count = 0;
        for (Node root : roots) count += countVisible(root);
        return count;
    }

    List<Row> visibleRows(int offset, int limit) {
        if (offset < 0 || limit < 0) throw new IllegalArgumentException("offset and limit must be non-negative");
        List<Row> rows = new ArrayList<>(limit);
        int[] skipped = {0};
        for (Node root : roots) {
            appendVisible(root, 0, offset, limit, skipped, rows);
            if (rows.size() == limit) break;
        }
        return rows;
    }

    static List<Node> fromIndentedLines(List<String> lines) {
        List<IndentedNode> roots = new ArrayList<>();
        List<IndentedNode> parents = new ArrayList<>();
        for (String line : lines) {
            if (line.isBlank()) continue;
            int indentation = indentation(line);
            while (!parents.isEmpty() && parents.getLast().indentation >= indentation) parents.removeLast();

            IndentedNode node = new IndentedNode(indentation, line.stripLeading());
            if (parents.isEmpty()) roots.add(node);
            else parents.getLast().children.add(node);
            parents.add(node);
        }
        return roots.stream().map(PacketTreeModel::toNode).toList();
    }

    private static int indentation(String line) {
        int indentation = 0;
        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) == ' ') indentation++;
            else if (line.charAt(i) == '\t') indentation += 4;
            else break;
        }
        return indentation;
    }

    private static Node toNode(IndentedNode node) {
        if (node.children.isEmpty()) return Node.leaf(node.label);
        return Node.lazy(node.label, () -> node.children.stream().map(PacketTreeModel::toNode).toList());
    }

    private static int countVisible(Node node) {
        int count = 1;
        if (node.expanded) {
            for (Node child : node.children()) count += countVisible(child);
        }
        return count;
    }

    private static void appendVisible(Node node, int depth, int offset, int limit, int[] skipped, List<Row> rows) {
        if (rows.size() >= limit) return;
        if (skipped[0] < offset) {
            skipped[0]++;
        } else {
            rows.add(new Row(node, depth));
        }

        if (node.expanded) {
            for (Node child : node.children()) {
                appendVisible(child, depth + 1, offset, limit, skipped, rows);
                if (rows.size() >= limit) return;
            }
        }
    }

    record Row(Node node, int depth) {
    }

    private static final class IndentedNode {
        private final int indentation;
        private final String label;
        private final List<IndentedNode> children = new ArrayList<>();

        private IndentedNode(int indentation, String label) {
            this.indentation = indentation;
            this.label = label;
        }
    }

    static final class Node {
        private final String label;
        private final Supplier<List<Node>> childFactory;
        private final boolean asynchronous;
        private List<Node> children;
        private boolean expanded;
        private boolean loading;

        private Node(String label, Supplier<List<Node>> childFactory, boolean asynchronous) {
            this.label = label;
            this.childFactory = childFactory;
            this.asynchronous = asynchronous;
        }

        static Node leaf(String label) {
            return new Node(label, null, false);
        }

        static Node lazy(String label, Supplier<List<Node>> children) {
            return new Node(label, children, false);
        }

        static Node asynchronous(String label, Supplier<List<Node>> children) {
            return new Node(label, children, true);
        }

        String label() {
            return label;
        }

        boolean hasChildren() {
            if (asynchronous) return children == null || !children.isEmpty();
            return childFactory != null && (children == null || !children.isEmpty());
        }

        boolean expanded() {
            return expanded;
        }

        boolean loading() {
            return loading;
        }

        boolean asynchronous() {
            return asynchronous;
        }

        boolean beginAsyncExpansion() {
            if (!asynchronous) throw new IllegalStateException("Node is not asynchronous");
            expanded = true;
            if (children != null || loading) return false;
            loading = true;
            return true;
        }

        List<Node> loadAsyncChildren() {
            if (!asynchronous) throw new IllegalStateException("Node is not asynchronous");
            return childFactory.get();
        }

        void setExpanded(boolean expanded) {
            this.expanded = expanded;
        }

        void completeAsyncExpansion(List<Node> children) {
            if (!asynchronous) throw new IllegalStateException("Node is not asynchronous");
            this.children = List.copyOf(children);
            this.loading = false;
        }

        void toggle() {
            if (asynchronous) {
                expanded = !expanded;
                return;
            }
            if (!hasChildren()) return;
            if (!expanded && children == null) children = List.copyOf(childFactory.get());
            expanded = !expanded;
        }

        private List<Node> children() {
            return children == null ? List.of() : children;
        }
    }
}