package com.theking.client.module.impl;

import com.theking.client.module.Category;
import com.theking.client.module.Mod;
import com.theking.client.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class HudModules {
    private HudModules() {}

    /** Base: un cuadro de texto posicionado en % de la pantalla. */
    public abstract static class HudBase extends Mod {
        public final NumberSetting x;
        public final NumberSetting y;
        public final BoolSetting background = add(new BoolSetting("Fondo", true));

        protected HudBase(String id, String name, double defX, double defY) {
            super(id, name, Category.HUD, false);
            x = add(new NumberSetting("Posición X (%)", defX, 0, 100, 1));
            y = add(new NumberSetting("Posición Y (%)", defY, 0, 100, 1));
        }

        protected int px(DrawContext ctx) { return (int) (ctx.getScaledWindowWidth() * x.asDouble() / 100.0); }
        protected int py(DrawContext ctx) { return (int) (ctx.getScaledWindowHeight() * y.asDouble() / 100.0); }

        protected abstract List<String> lines(MinecraftClient mc);

        @Override
        public void onHud(DrawContext ctx, MinecraftClient mc) {
            if (mc.player == null) return;
            List<String> lines = lines(mc);
            if (lines.isEmpty()) return;
            var tr = mc.textRenderer;
            int w = 0;
            for (String l : lines) w = Math.max(w, tr.getWidth(l));
            int h = lines.size() * 10;
            int x0 = Math.min(px(ctx), ctx.getScaledWindowWidth() - w - 4);
            int y0 = Math.min(py(ctx), ctx.getScaledWindowHeight() - h - 4);
            if (background.on()) ctx.fill(x0 - 3, y0 - 3, x0 + w + 3, y0 + h + 1, 0x90000000);
            ctx.fill(x0 - 3, y0 - 3, x0 - 2, y0 + h + 1, InterfaceModule.accentColor());
            int yy = y0;
            for (String l : lines) {
                ctx.drawTextWithShadow(tr, l, x0, yy, 0xFFFFFFFF);
                yy += 10;
            }
        }
    }

    public static class Fps extends HudBase {
        public Fps() { super("hud_fps", "FPS", 1, 1); }
        @Override protected List<String> lines(MinecraftClient mc) { return List.of("FPS: " + mc.getCurrentFps()); }
    }

    public static class Ping extends HudBase {
        public Ping() { super("hud_ping", "Ping", 1, 6); }
        @Override protected List<String> lines(MinecraftClient mc) {
            PlayerListEntry e = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            return List.of("Ping: " + (e == null || mc.isInSingleplayer() ? "-" : e.getLatency() + " ms"));
        }
    }

    public static class Coords extends HudBase {
        public final BoolSetting direction = add(new BoolSetting("Mostrar dirección", true));
        public Coords() { super("hud_coords", "Coordenadas", 1, 12); }
        @Override protected List<String> lines(MinecraftClient mc) {
            String xyz = "XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ();
            if (!direction.on()) return List.of(xyz);
            return List.of(xyz, "Mirando: " + mc.player.getHorizontalFacing().asString());
        }
    }

    public static class Cps extends HudBase {
        public Cps() { super("hud_cps", "CPS", 1, 20); }
        @Override protected List<String> lines(MinecraftClient mc) {
            return List.of("CPS: " + com.theking.client.util.Cps.left() + " | " + com.theking.client.util.Cps.right());
        }
    }

    public static class Clock extends HudBase {
        private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
        public Clock() { super("hud_clock", "Reloj", 1, 26); }
        @Override protected List<String> lines(MinecraftClient mc) { return List.of(LocalTime.now().format(FMT)); }
    }

    /** Muestra armadura y objeto en mano con su durabilidad. */
    public static class Armor extends Mod {
        public final NumberSetting x = add(new NumberSetting("Posición X (%)", 98, 0, 100, 1));
        public final NumberSetting y = add(new NumberSetting("Posición Y (%)", 40, 0, 100, 1));
        public final BoolSetting durability = add(new BoolSetting("Durabilidad", true));

        private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND
        };

        public Armor() { super("hud_armor", "Armadura", Category.HUD, false); }

        @Override
        public void onHud(DrawContext ctx, MinecraftClient mc) {
            if (mc.player == null) return;
            int x0 = (int) (ctx.getScaledWindowWidth() * x.asDouble() / 100.0) - 40;
            int yy = (int) (ctx.getScaledWindowHeight() * y.asDouble() / 100.0);
            x0 = Math.max(2, Math.min(x0, ctx.getScaledWindowWidth() - 60));
            for (EquipmentSlot slot : SLOTS) {
                ItemStack st = mc.player.getEquippedStack(slot);
                if (st.isEmpty()) continue;
                ctx.drawItem(st, x0 + 24, yy);
                if (durability.on() && st.isDamageable()) {
                    int left = st.getMaxDamage() - st.getDamage();
                    ctx.drawTextWithShadow(mc.textRenderer, String.valueOf(left), x0, yy + 4, 0xFFFFFFFF);
                }
                yy += 18;
            }
        }
    }
}
