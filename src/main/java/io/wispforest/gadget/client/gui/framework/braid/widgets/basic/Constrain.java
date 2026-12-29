package io.wispforest.gadget.client.gui.framework.braid.widgets.basic;

import io.wispforest.gadget.client.gui.framework.braid.core.Constraints;
import io.wispforest.gadget.client.gui.framework.braid.framework.widget.Widget;
import io.wispforest.gadget.client.gui.framework.braid.widgets.basic.ConstraintWidget;

public class Constrain extends ConstraintWidget {

    public final Constraints constraints;

    public Constrain(Constraints constraints, Widget child) {
        super(child);
        this.constraints = constraints;
    }

    @Override
    protected Constraints constraints() {
        return this.constraints;
    }
}
