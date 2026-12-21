package com.theking.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class ColorSetting extends Setting<Integer> {
    public static final String[] NAMES = {"Azul", "Violeta", "Rojo", "Verde", "Dorado", "Rosa", "Cian", "Blanco"};
    public static final int[] COLORS = {
        0xFF3B82F6, 0xFF8B5CF6, 0xFFEF4444, 0xFF22C55E, 0xFFF5B301, 0xFFEC4899, 0xFF06B6D4, 0xFFFFFFFF
    };

    private int idx = -1;

    public ColorSetting(String name, int def) {
        super(name, def);
        set(def);
    }

    @Override
    public void set(Integer v) {
        value = v | 0xFF000000;
        idx = -1;
        for (int i = 0; i < COLORS.length; i++) if (COLORS[i] == value) idx = i;
    }

    public void cycle(int dir) {
        int next = Math.floorMod((idx < 0 ? 0 : idx) + dir, COLORS.length);
        set(COLORS[next]);
    }

    public int argb() { return value; }

    @Override public JsonElement toJson() { return new JsonPrimitive(String.format("#%08X", value)); }

    @Override
    public void fromJson(JsonElement e) {
        String s = e.getAsString().trim();
        if (s.startsWith("#")) s = s.substring(1);
        long v = Long.parseLong(s, 16);
        if (s.length() <= 6) v |= 0xFF000000L;
        set((int) v);
    }

    @Override public String display() { return idx >= 0 ? NAMES[idx] : String.format("#%06X", value & 0xFFFFFF); }
}
