package io.wispforest.gadget.client.gui.framework.ui.core.adapters;

import com.mojang.blaze3d.platform.InputConstants;
import io.wispforest.gadget.Gadget;
import io.wispforest.gadget.client.gui.framework.renderdoc.RenderDoc;
import io.wispforest.gadget.client.gui.framework.ui.core.OwoUIGraphics;
import io.wispforest.gadget.client.gui.framework.ui.core.ParentUIComponent;
import io.wispforest.gadget.client.gui.framework.ui.core.Size;
import io.wispforest.gadget.client.gui.framework.ui.core.UIComponent;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;

public interface OwoUIAdapterBase<R extends ParentUIComponent> extends GuiEventListener, Renderable, NarratableEntry {
    State<R> owo$renderState();

    @Override
    default void extractRenderState(@NonNull GuiGraphicsExtractor graphics_, int mouseX, int mouseY, float a) {
        var graphics = OwoUIGraphics.of(graphics_);
        var state = owo$renderState();
        final boolean captureFrame = state.captureFrame;
        if (captureFrame) RenderDoc.startFrameCapture();
        try {
            State.Internal.RENDERING.set(true);

            final var delta = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaTicks();
            final var window = Minecraft.getInstance().getWindow();

            graphics.enableScissor(0, 0, window.getWidth(), window.getHeight());
            this.extractRenderState(graphics, state, mouseX, mouseY, a, delta);
            graphics.disableScissor();

            if (state.enableInspector) {
                OwoUIGraphics.drawInspector(graphics, state.rootComponent, mouseX, mouseY, !state.globalInspector);
            }
        } finally {
            if (captureFrame) RenderDoc.endFrameCapture();
            State.Internal.RENDERING.set(false);
            state.captureFrame = false;
        }
    }

    default void extractRenderState(@NonNull OwoUIGraphics graphics, @NonNull State<R> state, int mouseX, int mouseY, float partialTicks, float delta) {
        state.rootComponent.update(delta, mouseX, mouseY);
        state.rootComponent.draw(graphics, mouseX, mouseY, partialTicks, delta);
    }

    default void drawTooltip(@NonNull OwoUIGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        final var delta = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaTicks();
        this.drawTooltip(graphics, this.owo$renderState(), mouseX, mouseY, partialTicks, delta);
    }

    default void drawTooltip(@NonNull OwoUIGraphics graphics, @NonNull State<R> state, int mouseX, int mouseY, float partialTicks, float delta) {
        state.rootComponent.drawTooltip(graphics, mouseX, mouseY, partialTicks, delta);
        graphics.extractDeferredElements(mouseX, mouseY, partialTicks);
    }

    @Override
    default boolean isMouseOver(double mouseX, double mouseY) {
        return this.owo$renderState().rootComponent.isInBoundingBox(mouseX, mouseY);
    }

    @Override
    default void setFocused(boolean focused) {
        var state = this.owo$renderState();
        state.setFocused(focused);

        if (!focused) {
            state.clearFocus();
        }
    }

    @Override
    default boolean isFocused() {
        return this.owo$renderState().focused;
    }

    @Override
    default @Nullable ComponentPath nextFocusPath(@NonNull FocusNavigationEvent event) {
        if (!(event instanceof FocusNavigationEvent.TabNavigation(boolean forward))) return null;
        var state = this.owo$renderState();
        var handler = state.rootComponent.focusHandler();
        if (handler == null) return null;
        var children = new ArrayList<UIComponent>();
        state.rootComponent.collectDescendants(children);
        children.removeIf(child -> !child.canFocus(UIComponent.FocusSource.KEYBOARD_CYCLE));
        int current = state.focused ? children.indexOf(handler.focused()) : -1;
        int next = current < 0 ? (forward ? 0 : children.size() - 1) : current + (forward ? 1 : -1);
        if (next < 0 || next >= children.size()) return null;
        var target = children.get(next);
        return new ComponentPath() {
            @Override
            public @NonNull GuiEventListener component() {
                return OwoUIAdapterBase.this;
            }

            @Override
            public @NonNull GuiEventListener leafComponent() {
                return OwoUIAdapterBase.this;
            }

            @Override
            public void applyFocus(boolean focused) {
                state.setFocused(focused);
                if (focused) handler.focus(target, UIComponent.FocusSource.KEYBOARD_CYCLE);
            }
        };
    }

    @Override
    default boolean mouseClicked(@NonNull MouseButtonEvent click, boolean doubleClick) {
        var state = this.owo$renderState();
        return state.rootComponent.onMouseDown(this.rootLocalMouseEvent(click), doubleClick);
    }

    @Override
    default boolean mouseReleased(@NonNull MouseButtonEvent event) {
        return this.owo$renderState().rootComponent.onMouseUp(this.rootLocalMouseEvent(event));
    }

    @Override
    default boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        var root = this.owo$renderState().rootComponent;
        return root.onMouseScroll(x - root.x(), y - root.y(), scrollY);
    }

    @Override
    default boolean mouseDragged(@NonNull MouseButtonEvent event, double dx, double dy) {
        return this.owo$renderState().rootComponent.onMouseDrag(this.rootLocalMouseEvent(event), dx, dy);
    }

    private MouseButtonEvent rootLocalMouseEvent(@NonNull MouseButtonEvent event) {
        var root = this.owo$renderState().rootComponent;
        return new MouseButtonEvent(event.x() - root.x(), event.y() - root.y(), event.buttonInfo());
    }

    @Override
    default boolean keyPressed(@NonNull KeyEvent input) {
        var state = this.owo$renderState();
        if (input.isCycleFocus()) {
            return false;
        }

        if (Gadget.DEBUG && input.key() == InputConstants.KEY_LSHIFT) {
            if (input.hasControlDown()) {
                state.toggleInspector();
            } else if (input.hasAltDown()) {
                state.toggleGlobalInspector();
            }
        }

        if (Gadget.DEBUG && input.key() == InputConstants.KEY_R && RenderDoc.isAvailable()) {
            if (input.hasAltDown() && input.hasControlDown()) {
                state.captureFrame = true;
            }
        }

        return this.owo$renderState().rootComponent.onKeyPress(input);
    }

    @Override
    default boolean charTyped(@NonNull CharacterEvent event) {
        return this.owo$renderState().rootComponent.onCharTyped(event);
    }

    @Override
    default @NonNull NarrationPriority narrationPriority() {
        return NarrationPriority.NONE;
    }

    @Override
    default void updateNarration(@NonNull NarrationElementOutput output) {
    }

    default R rootComponent() {
        return this.owo$renderState().rootComponent;
    }

    default void inflateAndMount() {
        this.owo$renderState().inflateAndMount();
    }

    static boolean isRendering() {
        return State.Internal.RENDERING.get();
    }

    class State<R extends ParentUIComponent> {
        private final OwoUIAdapterBase<R> base;
        private boolean initialized = false;
        public boolean globalInspector = false;
        public boolean enableInspector = false;
        public boolean captureFrame = false;
        private boolean focused;
        private int x;
        private int y;
        private int width;
        private int height;

        public final R rootComponent;

        public State(OwoUIAdapterBase<R> base, int x, int y, int width, int height, R rootComponent) {
            this.base = base;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.rootComponent = rootComponent;
        }

        public void init(Screen screen) {
            if (initialized) throw new IllegalStateException("already initialized");
            initialized = true;
            ScreenEvents
                    .afterExtract(screen)
                    .register((_, graphics, mouseX, mouseY, tickProgress) -> base.drawTooltip(OwoUIGraphics.of(graphics), mouseX, mouseY, tickProgress));
            ScreenEvents.remove(screen).register(_ -> clearFocus());
        }

        public void moveAndResize(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;

            this.inflateAndMount();
        }

        public void inflateAndMount() {
            this.rootComponent.inflate(Size.of(this.width, this.height));
            this.rootComponent.mount(null, this.x, this.y);
        }

        public void clearFocus() {
            if (rootComponent.focusHandler() != null) {
                rootComponent.focusHandler().focus(null, UIComponent.FocusSource.MOUSE_CLICK);
            }
        }

        public void setFocused(boolean focused) {
            this.focused = focused;
        }

        public void toggleInspector() {
            this.enableInspector = !this.enableInspector;
        }

        public void toggleGlobalInspector() {
            this.globalInspector = !this.globalInspector;
        }

        private static class Internal {
            static final ThreadLocal<Boolean> RENDERING = ThreadLocal.withInitial(() -> false);
        }
    }
}
