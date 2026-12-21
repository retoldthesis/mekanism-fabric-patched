package mekanism.common.util;

import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.minecraft.class_1920;
import net.minecraft.class_2338;
import net.minecraft.class_3486;
import net.minecraft.class_3610;
import mekanism.api.FluidStack;

/** Vanilla water's render handler returns white without a world/pos; use the default water colour there. */
public final class FluidTint {
    private FluidTint() {}

    public static int color(FluidRenderHandler handler, class_1920 view, class_2338 pos, class_3610 state) {
        int c = handler.getFluidColor(view, pos, state);
        if (view == null && (c & 0xFFFFFF) == 0xFFFFFF && state != null && state.method_15767(class_3486.field_15517)) {
            return 0xFF3F76E4;
        }
        return c;
    }

    /** Final colour for a fluid stack: water with no tint information gets the default water blue. */
    public static int fix(int c, FluidStack stack) {
        if (stack != null && !stack.isEmpty() && (c & 0xFFFFFF) == 0xFFFFFF
                && stack.getFluid().method_15785().method_15767(class_3486.field_15517)) {
            return 0xFF3F76E4;
        }
        return c;
    }
}
