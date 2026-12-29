package io.wispforest.gadget.client.gui.framework.ui.component;

import io.wispforest.gadget.client.gui.framework.ui.core.CursorStyle;
import io.wispforest.gadget.client.gui.framework.ui.core.Size;
import io.wispforest.gadget.client.gui.framework.ui.core.Sizing;
import io.wispforest.gadget.client.gui.framework.ui.parsing.UIModel;
import io.wispforest.gadget.client.gui.framework.ui.parsing.UIParsing;
import io.wispforest.gadget.client.gui.framework.util.Observable;
import io.wispforest.gadget.mixin.client.gui.framework.ui.access.CheckboxAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import org.w3c.dom.Element;

import java.util.Map;
import java.util.function.Consumer;

public class CheckboxComponent extends Checkbox {

    protected final Observable<Boolean> listeners;

    protected CheckboxComponent(Component message) {
        super(0, 0, 0, message, Minecraft.getInstance().font, false, (checkbox, checked) -> {});
        this.listeners = Observable.of(this.selected());
        this.sizing(Sizing.content(), Sizing.fixed(20));
    }

    @Override
    public void onPress(InputWithModifiers input) {
        super.onPress(input);
        this.listeners.set(this.selected());
    }

    public CheckboxComponent checked(boolean checked) {
        ((CheckboxAccessor) this).owo$setSelected(checked);
        this.listeners.set(this.selected());
        return this;
    }

    public CheckboxComponent onChanged(Consumer<Boolean> listener) {
        this.listeners.observe(listener);
        return this;
    }

    @Override
    public void inflate(Size space) {
        super.inflate(space);
        ((CheckboxAccessor) this).owo$getTextWidget().setMaxWidth(this.width);
    }

    @Override
    public void setMessage(Component message) {
        super.setMessage(message);
        ((CheckboxAccessor)this).owo$getTextWidget().setMessage(message);
    }

    @Override
    public void parseProperties(UIModel model, Element element, Map<String, Element> children) {
        super.parseProperties(model, element, children);
        UIParsing.apply(children, "checked", UIParsing::parseBool, this::checked);
        UIParsing.apply(children, "text", UIParsing::parseText, this::setMessage);
    }

    public CursorStyle owo$preferredCursorStyle() {
        return CursorStyle.HAND;
    }
}
