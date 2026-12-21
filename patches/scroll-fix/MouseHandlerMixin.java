package mekanism.client.mixin;

import mekanism.client.ClientTickHandler;
import net.minecraft.class_310;
import net.minecraft.class_312;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_312.class)
public class MouseHandlerMixin {
    // method_1598 = MouseHandler.onScroll(window, xOffset, yOffset). Shift+scroll mode switching
    // (configurator, tanks, jetpack...). No @Local capture: only the raw wheel delta is needed.
    @Inject(method = "method_1598", at = @At("HEAD"), cancellable = true)
    private void mekanism$onScroll(long window, double xOffset, double yOffset, CallbackInfo ci) {
        class_310 mc = class_310.method_1551();
        if (mc != null && mc.field_1755 == null && mc.field_1724 != null) {
            double delta = yOffset != 0 ? yOffset : xOffset;
            if (delta != 0 && ClientTickHandler.onMouseScroll(delta)) {
                ci.cancel();
            }
        }
    }
}
