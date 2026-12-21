package com.theking.client.mixin;

import com.theking.client.module.impl.ZoomModule;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    /**
     * Se usa un CallbackInfoReturnable sin tipo y se comprueba la clase del valor en tiempo de ejecucion,
     * porque getFov devuelve double en unas versiones y float en otras.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void theking$zoom(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable cir) {
        float mul = ZoomModule.multiplier(tickDelta);
        if (mul <= 1.0001f) return;
        Object v = cir.getReturnValue();
        if (v instanceof Float f) cir.setReturnValue(f / mul);
        else if (v instanceof Double d) cir.setReturnValue(d / mul);
    }
}
