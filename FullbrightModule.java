package com.theking.client.module.impl;

import com.theking.client.module.Category;
import com.theking.client.module.Mod;

/** Brillo maximo: el mixin de SimpleOption hace que el gamma valga 16 mientras esta activo. */
public class FullbrightModule extends Mod {
    public static FullbrightModule INSTANCE;

    public FullbrightModule() {
        super("fullbright", "Brillo máximo", Category.VISUALS, false);
        INSTANCE = this;
    }

    public static boolean active() { return INSTANCE != null && INSTANCE.isEnabled(); }
}
