package com.theking.client.mixin;

import com.theking.client.module.impl.FullbrightModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SimpleOption.class)
public class SimpleOptionMixin<T> {
    /** Fullbright: cuando el modulo esta activo, la opcion de brillo (gamma) devuelve 16. */
    @SuppressWarnings("unchecked")
    @Inject(method = "getValue", at = @At("RETURN"), cancellable = true)
    private void theking$gamma(CallbackInfoReturnable<T> cir) {
        if (!FullbrightModule.active()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.options == null) return;
        if ((Object) this == mc.options.getGamma()) cir.setReturnValue((T) (Object) Double.valueOf(16.0));
    }
}
