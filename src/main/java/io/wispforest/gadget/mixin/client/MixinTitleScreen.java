package io.wispforest.gadget.mixin.client;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import io.wispforest.gadget.Gadget;
import io.wispforest.gadget.client.gui.GadgetScreen;
import io.wispforest.gadget.client.gui.TitleScreenButtonPosition;
import io.wispforest.gadget.client.gui.framework.ui.component.UIComponents;
import io.wispforest.gadget.client.gui.framework.ui.container.UIContainers;
import io.wispforest.gadget.client.gui.framework.ui.core.OwoUIAdapter;
import io.wispforest.gadget.client.gui.framework.ui.core.Sizing;
import io.wispforest.gadget.client.gui.framework.ui.core.UIComponent;
import io.wispforest.gadget.client.gui.framework.ui.core.adapters.OwoUIAdapterWidget;
import io.wispforest.gadget.mixin.client.gui.framework.ui.access.ScreenAccessor;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.FriendsButton;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class MixinTitleScreen implements TitleScreenButtonPosition {
    @Unique
    private int gadget$buttonX;
    @Unique
    private int gadget$childrenIndex;
    @Unique
    private int gadget$renderablesIndex;
    @Unique
    private int gadget$narratablesIndex;
    @Shadow
    private FriendsButton friends;

    @Override
    public int gadget$buttonX() {
        return this.gadget$buttonX;
    }

    @Override
    public int gadget$buttonY() {
        return this.friends.getY();
    }

    @Override
    public int gadget$childrenIndex() {
        return gadget$childrenIndex;
    }

    @Override
    public int gadget$renderablesIndex() {
        return gadget$renderablesIndex;
    }

    @Override
    public int gadget$narratablesIndex() {
        return gadget$narratablesIndex;
    }

    @Shadow
    protected abstract int getHorizontalPosition(int currentButton, int numberOfButtons, int buttonWidth);

    @Definition(id = "numberOfButtons", local = @Local(type = int.class, name = "numberOfButtons"))
    @Expression("numberOfButtons = ?")
    @Inject(method = "init", at = @At(value = "MIXINEXTRAS:EXPRESSION", shift = At.Shift.AFTER))
    private void adjustAmountOfIconButtons(CallbackInfo ci, @Local(name = "numberOfButtons") LocalIntRef numberOfButtons, @Share("addGadgetIconWidget") LocalBooleanRef addGadgetIconWidget) {
        if (Gadget.CONFIG.menuButtonEnabled()) {
            numberOfButtons.set(numberOfButtons.get() + 1);
            addGadgetIconWidget.set(true);
        }
    }

    @WrapOperation(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/TitleScreen;getHorizontalPosition(III)I"))
    private int replaceInlinedConstant(TitleScreen instance, int currentButton, int numberOfButtons, int buttonWidth, Operation<Integer> original, @Local(name = "numberOfButtons") int actualNumberOfButtons) {
        return original.call(instance, currentButton, actualNumberOfButtons, buttonWidth);
    }

    @Definition(id = "width", field = "Lnet/minecraft/client/gui/screens/TitleScreen;width:I")
    @Expression("this.width / 2 - 100")
    @Inject(method = "init", at = @At(value = "MIXINEXTRAS:EXPRESSION"), order = 930)
    private void addGadgetIconWidget(CallbackInfo ci, @Local(name = "currentButton") LocalIntRef currentButton, @Local(name = "topPos") int topPos, @Local(name = "numberOfButtons") int numberOfButtons, @Share("addGadgetIconWidget") LocalBooleanRef addGadgetIconWidget) {
        if (!addGadgetIconWidget.get()) return;
        currentButton.set(currentButton.get() + 1);
        Screen screen = (TitleScreen) (Object) this;

        screen.addRenderableWidget(Button
                .builder(Component
                        .translatable("text.gadget.menu_button")
                        .withStyle(ChatFormatting.BOLD)
                        .withColor(TextColor.fromRgb(0x0096FF)), _ -> Minecraft.getInstance().gui.setScreen(new GadgetScreen(screen)))
                .bounds(getHorizontalPosition(currentButton.get(), numberOfButtons, 20), topPos, 20, 20)
                .tooltip(Tooltip.create(Component.translatable("text.gadget.menu_button.tooltip")))
                .build());
    }
}
