package com.theking.client.module.impl;

import com.theking.client.module.Category;
import com.theking.client.module.Mod;
import com.theking.client.setting.*;

/** Tema y apariencia del menu. */
public class InterfaceModule extends Mod {
    public static InterfaceModule INSTANCE;

    public final ModeSetting theme = add(new ModeSetting("Tema", "AMOLED", "Oscuro", "AMOLED", "Claro"));
    public final ColorSetting accent = add(new ColorSetting("Color de acento", 0xFF3B82F6));
    public final NumberSetting dim = add(new NumberSetting("Oscurecer fondo del cliente (%)", 65, 0, 100, 5));
    public final BoolSetting animations = add(new BoolSetting("Animaciones", true));
    public final NumberSetting animSpeed = add(new NumberSetting("Velocidad de animación", 1.0, 0.5, 2.0, 0.1));

    public record Palette(int panel, int side, int row, int rowHover, int text, int muted) {}

    private static final Palette DARK = new Palette(0xFF1B1D26, 0xFF14161D, 0xFF262936, 0xFF2F3342, 0xFFEDEDF2, 0xFF8A8FA3);
    private static final Palette AMOLED = new Palette(0xFF000000, 0xFF080808, 0xFF141414, 0xFF1E1E1E, 0xFFF2F2F2, 0xFF858585);
    private static final Palette LIGHT = new Palette(0xFFF4F5F8, 0xFFE4E6EC, 0xFFFFFFFF, 0xFFE9ECF5, 0xFF1B1D26, 0xFF6B7080);

    public InterfaceModule() {
        super("client", "Interfaz", Category.CLIENT, true);
        INSTANCE = this;
    }

    public static Palette palette() {
        if (INSTANCE == null) return AMOLED;
        if (INSTANCE.theme.is("Claro")) return LIGHT;
        if (INSTANCE.theme.is("Oscuro")) return DARK;
        return AMOLED;
    }

    public static int accentColor() { return INSTANCE == null ? 0xFF3B82F6 : INSTANCE.accent.argb(); }
}
