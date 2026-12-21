package com.theking.client.module.impl;

import com.theking.client.module.Category;
import com.theking.client.module.Mod;
import com.theking.client.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Mira personalizada (reemplaza la de vanilla mientras esta activo). */
public class CrosshairModule extends Mod {
    public static CrosshairModule INSTANCE;

    public final ColorSetting color = add(new ColorSetting("Color de la mira", 0xFFFFFFFF));
    public final NumberSetting size = add(new NumberSetting("Tamaño", 5, 1, 12, 1));
    public final NumberSetting gap = add(new NumberSetting("Hueco", 2, 0, 8, 1));
    public final NumberSetting thickness = add(new NumberSetting("Grosor", 1, 1, 3, 1));
    public final BoolSetting dot = add(new BoolSetting("Punto central", false));

    public CrosshairModule() {
        super("crosshair", "Mira personalizada", Category.VISUALS, false);
        INSTANCE = this;
    }

    public static boolean replacesVanilla() { return INSTANCE != null && INSTANCE.isEnabled(); }

    @Override
    public void onHud(DrawContext ctx, MinecraftClient mc) {
        if (mc.currentScreen != null || !mc.options.getPerspective().isFirstPerson()) return;
        int cx = ctx.getScaledWindowWidth() / 2;
        int cy = ctx.getScaledWindowHeight() / 2;
        int c = color.argb();
        int s = size.asInt(), g = gap.asInt(), t = thickness.asInt();
        int a = t / 2, b = t - a; // reparte el grosor alrededor del centro
        ctx.fill(cx - g - s, cy - a, cx - g, cy + b, c);       // izquierda
        ctx.fill(cx + g, cy - a, cx + g + s, cy + b, c);       // derecha
        ctx.fill(cx - a, cy - g - s, cx + b, cy - g, c);       // arriba
        ctx.fill(cx - a, cy + g, cx + b, cy + g + s, c);       // abajo
        if (dot.on()) ctx.fill(cx - a, cy - a, cx + b, cy + b, c);
    }
}
