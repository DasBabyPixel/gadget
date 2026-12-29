package io.wispforest.gadget.client.gui.framework.braid.core.cursor;

import io.wispforest.gadget.client.gui.framework.braid.core.cursor.CursorStyle;
import org.lwjgl.glfw.GLFW;

public final class SystemCursorStyle implements CursorStyle {
    public final int glfwId;

    SystemCursorStyle(int glfwId) {
        this.glfwId = glfwId;
    }

    @Override
    public long allocate() {
        return GLFW.glfwCreateStandardCursor(this.glfwId);
    }
}
