package com.theking.client.gui;

import com.theking.client.config.ConfigManager;
import com.theking.client.config.ProfileCodec;
import com.theking.client.module.Category;
import com.theking.client.module.Mod;
import com.theking.client.module.ModuleManager;
import com.theking.client.module.impl.InterfaceModule;
import com.theking.client.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** Menu de modulos: categorias a la izquierda, modulos y ajustes a la derecha. */
public class ClickGuiScreen extends Screen {
    private static final int W = 440, H = 290, SIDE = 112;

    private record Row(Mod m, Setting<?> s, int y, int h) {}

    private int cat = 0;
    private Mod expanded;
    private double scroll;
    private NumberSetting dragging;
    private String status = "";
    private long statusUntil;
    private final long openedAt = System.currentTimeMillis();

    public ClickGuiScreen() {
        super(Text.literal("TheKing Client"));
    }

    @Override public boolean shouldPause() { return false; }

    // ---------- layout ----------
    private int px() { return (width - W) / 2; }
    private int py() { return (height - H) / 2; }
    private int cx() { return px() + SIDE + 8; }
    private int cy() { return py() + 36; }
    private int cw() { return W - SIDE - 16; }
    private int ch() { return H - 44; }
    private int sliderStart() { return cx() + cw() / 2; }
    private int sliderEnd() { return cx() + cw() - 46; }

    private List<Row> rows(boolean applyScroll) {
        List<Row> out = new ArrayList<>();
        int y = cy() - (applyScroll ? (int) scroll : 0);
        for (Mod m : ModuleManager.inCategory(Category.values()[cat])) {
            out.add(new Row(m, null, y, 22));
            y += 24;
            if (m == expanded) {
                for (Setting<?> s : m.settings) {
                    out.add(new Row(m, s, y, 20));
                    y += 20;
                }
                y += 4;
            }
        }
        return out;
    }

    private int totalHeight() {
        List<Row> r = rows(false);
        if (r.isEmpty()) return 0;
        Row last = r.get(r.size() - 1);
        return last.y() + last.h() - cy();
    }

    private void clampScroll() {
        scroll = Math.max(0, Math.min(scroll, Math.max(0, totalHeight() - ch())));
    }

    private void say(String msg) {
        status = msg;
        statusUntil = System.currentTimeMillis() + 3500;
    }

    // ---------- render ----------
    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        var pal = InterfaceModule.palette();
        int accent = InterfaceModule.accentColor();
        var tr = textRenderer;

        float anim = 1f;
        var im = InterfaceModule.INSTANCE;
        if (im != null && im.animations.on()) {
            float dur = 220f / Math.max(0.1f, im.animSpeed.asFloat());
            anim = Math.min(1f, (System.currentTimeMillis() - openedAt) / dur);
            anim = 1f - (1f - anim) * (1f - anim); // ease-out
        }

        int dimAlpha = (int) (255 * (im == null ? 0.6 : im.dim.asDouble() / 100.0) * anim);
        ctx.fill(0, 0, width, height, dimAlpha << 24);

        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, (1f - anim) * 18f, 0);

        int px = px(), py = py();
        ctx.fill(px - 1, py - 1, px + W + 1, py + H + 1, accent);   // borde
        ctx.fill(px, py, px + W, py + H, pal.panel());
        ctx.fill(px, py, px + SIDE, py + H, pal.side());

        ctx.drawText(tr, "TheKing", px + 10, py + 10, accent, true);
        ctx.drawText(tr, "Client", px + 10 + tr.getWidth("TheKing "), py + 10, pal.text(), true);

        // categorias
        Category[] cats = Category.values();
        for (int i = 0; i < cats.length; i++) {
            int y = py + 36 + i * 24;
            boolean sel = i == cat;
            boolean hover = in(mx, my, px + 6, y, SIDE - 12, 20);
            if (sel) ctx.fill(px + 6, y, px + SIDE - 6, y + 20, (accent & 0xFFFFFF) | 0x55000000);
            else if (hover) ctx.fill(px + 6, y, px + SIDE - 6, y + 20, pal.rowHover());
            if (sel) ctx.fill(px + 6, y, px + 8, y + 20, accent);
            ctx.drawText(tr, cats[i].label, px + 14, y + 6, sel ? pal.text() : pal.muted(), false);
        }

        // botones de perfil
        button(ctx, "Exportar perfil", px + 8, py + H - 50, SIDE - 16, 18, mx, my);
        button(ctx, "Importar perfil", px + 8, py + H - 28, SIDE - 16, 18, mx, my);

        // contenido
        ctx.drawText(tr, cats[cat].label, cx(), py + 14, pal.text(), true);
        ctx.enableScissor(cx(), cy(), cx() + cw(), cy() + ch());
        clampScroll();
        for (Row r : rows(true)) {
            if (r.y() + r.h() < cy() || r.y() > cy() + ch()) continue;
            if (r.s() == null) drawModuleRow(ctx, r, mx, my, pal, accent);
            else drawSettingRow(ctx, r, mx, my, pal, accent);
        }
        ctx.disableScissor();

        // pie
        String hint = System.currentTimeMillis() < statusUntil ? status : "Clic: activar · Clic derecho: ajustes · Shift derecho: cerrar";
        ctx.drawText(tr, hint, cx(), py + H - 12, pal.muted(), false);

        ctx.getMatrices().pop();
    }

    private void button(DrawContext ctx, String label, int x, int y, int w, int h, int mx, int my) {
        var pal = InterfaceModule.palette();
        ctx.fill(x, y, x + w, y + h, in(mx, my, x, y, w, h) ? pal.rowHover() : pal.row());
        ctx.drawText(textRenderer, label, x + (w - textRenderer.getWidth(label)) / 2, y + 5, pal.text(), false);
    }

    private void drawModuleRow(DrawContext ctx, Row r, int mx, int my, InterfaceModule.Palette pal, int accent) {
        int x = cx(), w = cw();
        boolean hover = in(mx, my, x, r.y(), w, r.h());
        ctx.fill(x, r.y(), x + w, r.y() + r.h(), hover ? pal.rowHover() : pal.row());
        if (r.m().isEnabled()) ctx.fill(x, r.y(), x + 2, r.y() + r.h(), accent);
        ctx.drawText(textRenderer, r.m().name, x + 10, r.y() + 7, pal.text(), false);
        if (!r.m().settings.isEmpty()) {
            String more = r.m() == expanded ? "-" : "+";
            ctx.drawText(textRenderer, more, x + w - 60, r.y() + 7, pal.muted(), false);
        }
        pill(ctx, x + w - 34, r.y() + 5, r.m().isEnabled(), accent, pal);
    }

    private void pill(DrawContext ctx, int x, int y, boolean on, int accent, InterfaceModule.Palette pal) {
        ctx.fill(x, y, x + 26, y + 12, on ? accent : pal.muted());
        int k = on ? x + 15 : x + 2;
        ctx.fill(k, y + 2, k + 9, y + 10, 0xFFFFFFFF);
    }

    private void drawSettingRow(DrawContext ctx, Row r, int mx, int my, InterfaceModule.Palette pal, int accent) {
        int x = cx() + 8, w = cw() - 8, y = r.y();
        Setting<?> s = r.s();
        ctx.fill(x, y, x + w, y + r.h() - 1, in(mx, my, x, y, w, r.h()) ? pal.rowHover() : pal.row());
        ctx.drawText(textRenderer, s.name, x + 8, y + 6, pal.text(), false);
        int right = x + w;
        if (s instanceof BoolSetting b) {
            pill(ctx, right - 34, y + 4, b.on(), accent, pal);
        } else if (s instanceof NumberSetting n) {
            int sx = sliderStart(), ex = sliderEnd();
            ctx.fill(sx, y + 9, ex, y + 11, pal.muted());
            int knob = sx + (int) ((ex - sx) * n.fraction());
            ctx.fill(sx, y + 9, knob, y + 11, accent);
            ctx.fill(knob - 2, y + 5, knob + 2, y + 15, accent);
            ctx.drawText(textRenderer, n.display(), ex + 8, y + 6, pal.muted(), false);
        } else if (s instanceof ColorSetting c) {
            int tw = textRenderer.getWidth(c.display());
            ctx.fill(right - tw - 24, y + 5, right - tw - 12, y + 15, c.argb());
            ctx.drawText(textRenderer, c.display(), right - tw - 8, y + 6, pal.muted(), false);
        } else {
            String d = s.display();
            ctx.drawText(textRenderer, "< " + d + " >", right - textRenderer.getWidth("< " + d + " >") - 8, y + 6, pal.muted(), false);
        }
    }

    // ---------- input ----------
    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int px = px(), py = py();

        Category[] cats = Category.values();
        for (int i = 0; i < cats.length; i++) {
            if (in(mx, my, px + 6, py + 36 + i * 24, SIDE - 12, 20)) {
                cat = i; scroll = 0; expanded = null;
                return true;
            }
        }
        if (in(mx, my, px + 8, py + H - 50, SIDE - 16, 18)) { exportProfile(); return true; }
        if (in(mx, my, px + 8, py + H - 28, SIDE - 16, 18)) { importProfile(); return true; }

        if (!in(mx, my, cx(), cy(), cw(), ch())) return super.mouseClicked(mx, my, button);

        for (Row r : rows(true)) {
            if (my < r.y() || my >= r.y() + r.h()) continue;
            if (r.s() == null) {
                if (button == 0) r.m().toggle();
                else if (button == 1 && !r.m().settings.isEmpty()) {
                    expanded = expanded == r.m() ? null : r.m();
                    clampScroll();
                }
                return true;
            }
            int dir = button == 1 ? -1 : 1;
            Setting<?> s = r.s();
            if (s instanceof BoolSetting b) b.toggle();
            else if (s instanceof ModeSetting m) m.cycle(dir);
            else if (s instanceof ColorSetting c) c.cycle(dir);
            else if (s instanceof NumberSetting n && button == 0 && mx >= sliderStart() - 4 && mx <= sliderEnd() + 4) {
                dragging = n;
                setFromMouse(n, mx);
            }
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    private void setFromMouse(NumberSetting n, double mx) {
        double f = (mx - sliderStart()) / (double) (sliderEnd() - sliderStart());
        f = Math.max(0, Math.min(1, f));
        n.set(n.min + f * (n.max - n.min));
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null && button == 0) {
            setFromMouse(dragging, mx);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        scroll -= vertical * 20;
        clampScroll();
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void removed() {
        ConfigManager.save();
        super.removed();
    }

    // ---------- perfiles ----------
    private void exportProfile() {
        MinecraftClient mc = MinecraftClient.getInstance();
        String author = mc.getSession() == null ? "" : mc.getSession().getUsername();
        mc.keyboard.setClipboard(ProfileCodec.encode("Mi perfil", author));
        say("Perfil copiado al portapapeles");
    }

    private void importProfile() {
        MinecraftClient mc = MinecraftClient.getInstance();
        try {
            int n = ProfileCodec.decode(mc.keyboard.getClipboard());
            say("Perfil importado (" + n + " valores)");
        } catch (Exception e) {
            say("El portapapeles no tiene un código de perfil válido");
        }
    }
}
