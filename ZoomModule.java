package com.theking.client.module.impl;

import com.theking.client.module.Category;
import com.theking.client.module.Mod;
import com.theking.client.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;

/** Zoom manteniendo una tecla (por defecto C). */
public class ZoomModule extends Mod {
    public static ZoomModule INSTANCE;
    public static KeyBinding KEY;

    public final NumberSetting factor = add(new NumberSetting("Factor de zoom", 4, 1.5, 10, 0.5));
    public final BoolSetting smooth = add(new BoolSetting("Zoom suave", true));

    private float prev = 1f, cur = 1f;

    public ZoomModule() {
        super("zoom", "Zoom", Category.VISUALS, true);
        INSTANCE = this;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        prev = cur;
        float target = (KEY != null && KEY.isPressed() && mc.currentScreen == null) ? factor.asFloat() : 1f;
        cur = smooth.on() ? cur + (target - cur) * 0.4f : target;
    }

    /** Multiplicador (>1 = mas zoom) interpolado entre ticks. */
    public static float multiplier(float tickDelta) {
        ZoomModule z = INSTANCE;
        if (z == null || !z.isEnabled()) return 1f;
        return z.prev + (z.cur - z.prev) * tickDelta;
    }
}
