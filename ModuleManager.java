package com.theking.client.module;

import com.theking.client.module.impl.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    private static final List<Mod> MODS = new ArrayList<>();

    private ModuleManager() {}

    public static void init() {
        if (!MODS.isEmpty()) return;
        // Cliente
        MODS.add(new InterfaceModule());
        // Rendimiento
        MODS.add(new PerformanceModule());
        MODS.add(new OptimizedModule());
        // HUD
        MODS.add(new HudModules.Fps());
        MODS.add(new HudModules.Ping());
        MODS.add(new HudModules.Coords());
        MODS.add(new HudModules.Cps());
        MODS.add(new HudModules.Clock());
        MODS.add(new HudModules.Armor());
        // Visuales
        MODS.add(new ZoomModule());
        MODS.add(new FullbrightModule());
        MODS.add(new CrosshairModule());
        // Cosmeticos
        MODS.add(new CosmeticsModule());
    }

    public static List<Mod> all() { return Collections.unmodifiableList(MODS); }

    public static List<Mod> inCategory(Category c) {
        List<Mod> out = new ArrayList<>();
        for (Mod m : MODS) if (m.category == c) out.add(m);
        return out;
    }

    public static Mod byId(String id) {
        for (Mod m : MODS) if (m.id.equals(id)) return m;
        return null;
    }
}
