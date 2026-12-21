package com.theking.client.module.impl;

import com.theking.client.module.Category;
import com.theking.client.module.Mod;
import com.theking.client.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Identifier;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Cosmeticos LOCALES: solo los ves tu. Capa (textura propia) y halo/aura hechos con particulas.
 * Las particulas solo se generan en tercera persona.
 */
public class CosmeticsModule extends Mod {
    public static CosmeticsModule INSTANCE;

    public final ModeSetting cape = add(new ModeSetting("Capa", "Ninguna", "Ninguna", "Hielo", "Fuego", "Real", "Sombra"));
    public final ModeSetting halo = add(new ModeSetting("Halo", "Ninguno", "Ninguno", "Dorado", "Hielo", "Real"));
    public final ModeSetting aura = add(new ModeSetting("Aura", "Ninguna", "Ninguna", "Llama", "Escarcha", "Vacío", "Estelar"));

    public CosmeticsModule() {
        super("cosmetics", "Cosméticos", Category.COSMETICS, true);
        INSTANCE = this;
    }

    /** Textura de capa elegida, o null si no hay. Usado por el mixin de AbstractClientPlayerEntity. */
    public static Identifier capeTexture() {
        CosmeticsModule m = INSTANCE;
        if (m == null || !m.isEnabled()) return null;
        String file = switch (m.cape.get()) {
            case "Hielo" -> "ice";
            case "Fuego" -> "fire";
            case "Real" -> "royal";
            case "Sombra" -> "shadow";
            default -> null;
        };
        return file == null ? null : Identifier.of("theking_client", "textures/cape/" + file + ".png");
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || p.isInvisible()) return;
        if (mc.options.getPerspective().isFirstPerson()) return;

        ThreadLocalRandom r = ThreadLocalRandom.current();

        if (!halo.is("Ninguno")) {
            int rgb = switch (halo.get()) {
                case "Hielo" -> 0x8FE3FF;
                case "Real" -> 0xA070FF;
                default -> 0xFFD54A;
            };
            ParticleEffect dust = new DustParticleEffect(rgb, 0.7f);
            long t = mc.world.getTime();
            for (int i = 0; i < 3; i++) {
                double ang = t * 0.30 + i * (Math.PI * 2 / 3);
                mc.world.addParticle(dust,
                    p.getX() + Math.cos(ang) * 0.32,
                    p.getY() + p.getHeight() + 0.28,
                    p.getZ() + Math.sin(ang) * 0.32,
                    0, 0, 0);
            }
        }

        if (!aura.is("Ninguna")) {
            ParticleEffect fx = switch (aura.get()) {
                case "Llama" -> ParticleTypes.FLAME;
                case "Escarcha" -> ParticleTypes.SNOWFLAKE;
                case "Vacío" -> ParticleTypes.PORTAL;
                default -> ParticleTypes.END_ROD;
            };
            for (int i = 0; i < 2; i++) {
                double ang = r.nextDouble() * Math.PI * 2;
                double rad = 0.5 + r.nextDouble() * 0.3;
                mc.world.addParticle(fx,
                    p.getX() + Math.cos(ang) * rad,
                    p.getY() + r.nextDouble() * p.getHeight(),
                    p.getZ() + Math.sin(ang) * rad,
                    0, 0.02, 0);
            }
        }
    }
}
