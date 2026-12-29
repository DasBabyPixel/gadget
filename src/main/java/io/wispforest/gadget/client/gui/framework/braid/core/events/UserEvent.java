package io.wispforest.gadget.client.gui.framework.braid.core.events;

import io.wispforest.gadget.client.gui.framework.braid.core.events.CharInputEvent;
import io.wispforest.gadget.client.gui.framework.braid.core.events.CloseEvent;
import io.wispforest.gadget.client.gui.framework.braid.core.events.FilesDroppedEvent;
import io.wispforest.gadget.client.gui.framework.braid.core.events.KeyPressEvent;
import io.wispforest.gadget.client.gui.framework.braid.core.events.KeyReleaseEvent;
import io.wispforest.gadget.client.gui.framework.braid.core.events.MouseButtonPressEvent;
import io.wispforest.gadget.client.gui.framework.braid.core.events.MouseButtonReleaseEvent;
import io.wispforest.gadget.client.gui.framework.braid.core.events.MouseMoveEvent;
import io.wispforest.gadget.client.gui.framework.braid.core.events.MouseScrollEvent;

public sealed interface UserEvent permits CloseEvent, CharInputEvent, FilesDroppedEvent, KeyPressEvent, KeyReleaseEvent, MouseButtonPressEvent, MouseButtonReleaseEvent, MouseMoveEvent, MouseScrollEvent {}
