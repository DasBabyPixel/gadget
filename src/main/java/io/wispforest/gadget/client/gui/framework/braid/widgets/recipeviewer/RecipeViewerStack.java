package io.wispforest.gadget.client.gui.framework.braid.widgets.recipeviewer;

import io.wispforest.gadget.client.gui.framework.braid.framework.instance.SingleChildWidgetInstance;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.SingleChildInstanceWidget;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.Widget;
import io.wispforest.gadget.client.gui.framework.util.ViewerStack;

import java.util.function.Supplier;

public class RecipeViewerStack extends SingleChildInstanceWidget {
    public final Supplier<ViewerStack> stackProvider;

    public RecipeViewerStack(Supplier<ViewerStack> stackProvider, Widget child) {
        super(child);
        this.stackProvider = stackProvider;
    }

    @Override
    public SingleChildWidgetInstance<?> instantiate() {
        return new Instance(this);
    }

    public static class Instance extends SingleChildWidgetInstance.ShrinkWrap<RecipeViewerStack> {
        public Instance(RecipeViewerStack widget) {
            super(widget);
        }
    }
}
