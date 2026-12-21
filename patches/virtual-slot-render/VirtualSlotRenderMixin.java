package mekanism.client.mixin;

import mekanism.common.inventory.container.slot.IVirtualSlot;
import net.minecraft.class_1735;
import net.minecraft.class_332;
import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_465.class)
public class VirtualSlotRenderMixin {
    // method_2385 = AbstractContainerScreen.renderSlot (private in vanilla, so Mekanism's override
    // can't exist on Fabric). Virtual slots (upgrade window, crafting window) must not be drawn by
    // vanilla at (0,0); instead hand their stack to the GuiVirtualSlot element that draws them.
    @Inject(method = "method_2385", at = @At("HEAD"), cancellable = true)
    private void mekanism$renderVirtualSlot(class_332 graphics, class_1735 slot, CallbackInfo ci) {
        if (slot instanceof IVirtualSlot virtual) {
            virtual.updateRenderInfo(slot.method_7677(), false, null);
            ci.cancel();
        }
    }
}
