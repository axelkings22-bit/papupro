package com.theking.client.module.impl;

import com.theking.client.module.Category;
import com.theking.client.module.Mod;
import com.theking.client.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

/** No dibuja entidades que estan mas lejos que cierta distancia. */
public class OptimizedModule extends Mod {
    public static OptimizedModule INSTANCE;

    public final BoolSetting cullEntities = add(new BoolSetting("Entity culling por distancia", true));
    public final NumberSetting distance = add(new NumberSetting("Distancia de entidades (bloques)", 44, 16, 128, 4));
    public final BoolSetting keepPlayers = add(new BoolSetting("Nunca ocultar jugadores", true));

    public OptimizedModule() {
        super("optimized", "Optimizado", Category.PERFORMANCE, true);
        INSTANCE = this;
    }

    /** Llamado desde el mixin de EntityRenderDispatcher. x,y,z = posicion de la camara. */
    public static boolean shouldCull(Entity e, double x, double y, double z) {
        OptimizedModule m = INSTANCE;
        if (m == null || !m.isEnabled() || !m.cullEntities.on()) return false;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (e == mc.player || e == mc.getCameraEntity()) return false;
        if (m.keepPlayers.on() && e instanceof PlayerEntity) return false;
        double d = m.distance.asDouble();
        return e.squaredDistanceTo(x, y, z) > d * d;
    }
}
