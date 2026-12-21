package com.theking.client.mixin;

import com.theking.client.util.Cps;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void theking$cps(long window, int button, int action, int mods, CallbackInfo ci) {
        if (action == 1) Cps.click(button); // GLFW_PRESS
    }
}
