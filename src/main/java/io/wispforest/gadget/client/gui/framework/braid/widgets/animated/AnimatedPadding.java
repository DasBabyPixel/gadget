package io.wispforest.gadget.client.gui.framework.braid.widgets.animated;

import io.wispforest.gadget.client.gui.framework.braid.animation.AutomaticallyAnimatedWidget;
import io.wispforest.gadget.client.gui.framework.braid.animation.Easing;
import io.wispforest.gadget.client.gui.framework.braid.animation.InsetsLerp;
import io.wispforest.gadget.client.gui.framework.braid.core.Insets;
import io.wispforest.gadget.client.gui.framework.braid.framework.BuildContext;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.Widget;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.Padding;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;

public class AnimatedPadding extends AutomaticallyAnimatedWidget {
    public final Insets insets;
    public final @Nullable Widget child;

    public AnimatedPadding(Duration duration, Easing easing, Insets insets, @Nullable Widget child) {
        super(duration, easing);
        this.insets = insets;
        this.child = child;
    }

    @Override
    public State createState() {
        return new State();
    }

    public static class State extends AutomaticallyAnimatedWidget.State<AnimatedPadding> {

        private InsetsLerp insets;

        @Override
        protected void updateLerps() {
            this.insets = this.visitLerp(this.insets, this.widget().insets, InsetsLerp::new);
        }

        @Override
        public Widget build(BuildContext context) {
            return new Padding(
                this.insets.compute(this.animationValue()),
                this.widget().child
            );
        }
    }
}
