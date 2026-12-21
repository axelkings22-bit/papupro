package com.theking.client.module.impl;

import com.theking.client.module.Category;
import com.theking.client.module.Mod;
import com.theking.client.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.option.GameOptionsScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;

/** Limita los FPS cuando la ventana no tiene foco o hay un menu abierto. */
public class PerformanceModule extends Mod {
    public static PerformanceModule INSTANCE;

    public final BoolSetting limitUnfocused = add(new BoolSetting("Limitar FPS sin foco", true));
    public final NumberSetting unfocusedFps = add(new NumberSetting("FPS sin foco", 15, 10, 60, 5));
    public final BoolSetting limitMenus = add(new BoolSetting("Limitar FPS en menús", true));
    public final NumberSetting menuFps = add(new NumberSetting("FPS en menús", 60, 20, 144, 5));

    /** FPS maximos reales del jugador mientras estamos aplicando un limite. */
    private static Integer saved;

    public PerformanceModule() {
        super("performance", "Rendimiento", Category.PERFORMANCE, true);
        INSTANCE = this;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        int target = -1;
        if (limitUnfocused.on() && !mc.isWindowFocused()) target = unfocusedFps.asInt();
        // No limitamos dentro de las pantallas de opciones: ahi Minecraft guarda options.txt y se persistiria el limite.
        boolean inOptions = mc.currentScreen instanceof OptionsScreen || mc.currentScreen instanceof GameOptionsScreen;
        if (limitMenus.on() && mc.currentScreen != null && !inOptions) {
            int t = menuFps.asInt();
            target = target < 0 ? t : Math.min(target, t);
        }

        var opt = mc.options.getMaxFps();
        if (target > 0) {
            if (saved == null) saved = opt.getValue();
            if (saved > target && opt.getValue() != target) opt.setValue(target);
        } else {
            restore();
        }
    }

    @Override
    protected void onDisable() { restore(); }

    /** Devuelve el limite de FPS que tenia el jugador (tambien se llama al cerrar el juego). */
    public static void restore() {
        if (saved == null) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.options != null) mc.options.getMaxFps().setValue(saved);
        saved = null;
    }
}
