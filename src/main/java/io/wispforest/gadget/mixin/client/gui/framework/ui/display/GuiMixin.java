package io.wispforest.gadget.mixin.client.gui.framework.ui.display;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.wispforest.gadget.Gadget;
import io.wispforest.gadget.client.gui.framework.braid.core.cursor.SystemCursorStyle;
import io.wispforest.gadget.client.gui.framework.braid.display.BraidDisplayBinding;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Hud.class)
public class GuiMixin {

    @ModifyExpressionValue(method = "extractCrosshair", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/Hud;CROSSHAIR_SPRITE:Lnet/minecraft/resources/Identifier;", opcode = Opcodes.GETSTATIC))
    private Identifier injectDisplayCrosshair(Identifier original) {
        if (BraidDisplayBinding.targetDisplay == null) return original;

        var cursorStyle = BraidDisplayBinding.targetDisplay.display().app.surface.currentCursorStyle();
        if (!(cursorStyle instanceof SystemCursorStyle systemStyle)) return original;

        return switch (systemStyle.glfwId) {
            case GLFW.GLFW_RESIZE_NESW_CURSOR -> Gadget.id("cursors/nesw_resize");
            case GLFW.GLFW_RESIZE_NWSE_CURSOR -> Gadget.id("cursors/nwse_resize");
            case GLFW.GLFW_VRESIZE_CURSOR -> Gadget.id("cursors/vertical_resize");
            case GLFW.GLFW_HRESIZE_CURSOR -> Gadget.id("cursors/horizontal_resize");
            case GLFW.GLFW_RESIZE_ALL_CURSOR -> Gadget.id("cursors/all_resize");
            case GLFW.GLFW_CROSSHAIR_CURSOR -> Gadget.id("cursors/crosshair");
            case GLFW.GLFW_HAND_CURSOR -> Gadget.id("cursors/hand");
            case 0 -> Gadget.id("cursors/none");
            default -> original;
        };
    }

}
