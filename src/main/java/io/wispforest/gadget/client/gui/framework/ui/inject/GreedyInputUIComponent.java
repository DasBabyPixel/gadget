package io.wispforest.gadget.client.gui.framework.ui.inject;

import io.wispforest.gadget.client.gui.framework.ui.core.UIComponent;

/**
 * A marker interface for components which consume
 * text input when focused - this is used to prevent handled
 * screens from closing when said component is focused and the
 * inventory key is pressed
 */
public interface GreedyInputUIComponent extends UIComponent {}