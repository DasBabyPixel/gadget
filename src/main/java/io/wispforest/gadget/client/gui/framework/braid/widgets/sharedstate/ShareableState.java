package io.wispforest.gadget.client.gui.framework.braid.widgets.sharedstate;

import io.wispforest.gadget.client.gui.framework.braid.core.Listenable;

public abstract class ShareableState extends Listenable {

    public void setState(Runnable fn) {
        fn.run();
        this.notifyListeners();
    }

    public ShareableState self() {
        return this;
    }
}
