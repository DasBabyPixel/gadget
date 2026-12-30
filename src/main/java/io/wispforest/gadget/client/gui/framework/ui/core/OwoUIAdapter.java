package io.wispforest.gadget.client.gui.framework.ui.core;

import io.wispforest.gadget.client.gui.framework.ui.core.adapters.OwoUIAdapterBase;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;

import java.util.function.BiFunction;

/**
 * A UI adapter constitutes the main entrypoint to using owo-ui.
 * It takes care of rendering the UI tree correctly, handles input events
 * and cursor styling as well as the component inspector.
 * <p>
 * Additionally, the adapter implements all interfaces required for it
 * to be treated as a normal widget by the vanilla screen system - this means
 * even if you choose to not use {@link io.wispforest.gadget.client.gui.framework.ui.base.BaseOwoScreen}
 * you can always simply add it as a widget and get most of the functionality
 * working out of the box
 * <p>
 * To draw the UI tree managed by this adapter, call {@link OwoUIAdapter#extractRenderState(GuiGraphicsExtractor, int, int, float)}.
 * Note that this does not draw the current tooltip of the UI - this must be done separately
 * by invoking {@link #drawTooltip(GuiGraphicsExtractor, int, int, float)}. If in a scenario with multiple adapters
 * or other sources rendering UI elements to the screen, it is generally desirable to delay tooltip
 * drawing until after all UI is drawn to avoid layering issues.
 *
 * @see io.wispforest.gadget.client.gui.framework.ui.base.BaseOwoScreen
 */
public class OwoUIAdapter<R extends ParentUIComponent> implements OwoUIAdapterBase<R> {

    private final State<R> state;
    public final R rootComponent;

    public int inspectorZOffset = 1000;

    protected OwoUIAdapter(int x, int y, int width, int height, R rootComponent) {
        this.state = new State<>(this, x, y, width, height, rootComponent);
        this.rootComponent = state.rootComponent;
    }

    @Override
    public State<R> owo$renderState() {
        return state;
    }

    /**
     * Create a UI adapter for the given screen. This also sets it up
     * to be rendered and receive input events, without needing you to
     * do any more setup
     *
     * @param screen             The screen for which to create an adapter
     * @param rootComponentMaker A function which will create the root component of this screen
     * @param <R>                The mapType of root component the created adapter will use
     * @return The new UI adapter, already set up for the given screen
     */
    public static <R extends ParentUIComponent> OwoUIAdapter<R> create(Screen screen, BiFunction<Sizing, Sizing, R> rootComponentMaker) {
        var adapter = createWithoutScreen(0, 0, screen.width, screen.height, rootComponentMaker);
        adapter.owo$renderState().init(screen);
        screen.addRenderableWidget(adapter);
        screen.setFocused(adapter);

        return adapter;
    }

    /**
     * Create a new UI adapter without the specific context of a screen - use this
     * method when you want to embed owo-ui into a different context
     *
     * @param x                  The x-coordinate of the top-left corner of the root component
     * @param y                  The y-coordinate of the top-left corner of the root component
     * @param width              The width of the available area, in pixels
     * @param height             The height of the available area, in pixels
     * @param rootComponentMaker A function which will create the root component of the adapter
     * @param <R>                The mapType of root component the created adapter will use
     * @return The new UI adapter, ready for layout inflation
     */
    public static <R extends ParentUIComponent> OwoUIAdapter<R> createWithoutScreen(int x, int y, int width, int height, BiFunction<Sizing, Sizing, R> rootComponentMaker) {
        var rootComponent = rootComponentMaker.apply(Sizing.fill(100), Sizing.fill(100));
        return new OwoUIAdapter<>(x, y, width, height, rootComponent);
    }

    /**
     * Begin the layout process of the UI tree and
     * mount the tree once the layout is inflated
     * <p>
     * After this method has executed, this adapter is ready for rendering
     */
    public void inflateAndMount() {
        this.state.inflateAndMount();
    }

    public void moveAndResize(int x, int y, int width, int height) {
        this.state.moveAndResize(x, y, width, height);
    }

    /**
     * Dispose this UI adapter - this will destroy the cursor
     * objects held onto by this adapter and stop updating the cursor style
     * <p>
     * After this method has executed, this adapter can safely be garbage-collected
     */
    // TODO properly dispose root component
    public void dispose() {
    }

    /**
     * Draw the current tooltip of the UI managed by this adapter. This method
     * must not be called without a previous, corresponding call to {@link #extractRenderState(GuiGraphicsExtractor, int, int, float)}
     *
     * @since 0.12.19
     */
    public void drawTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        this.drawTooltip(OwoUIGraphics.of(graphics), mouseX, mouseY, partialTicks);
    }
}
