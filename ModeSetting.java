package com.theking.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class ModeSetting extends Setting<String> {
    public final String[] modes;
    private int idx;

    public ModeSetting(String name, String def, String... modes) {
        super(name, def);
        this.modes = modes;
        set(def);
    }

    @Override
    public void set(String v) {
        for (int i = 0; i < modes.length; i++) {
            if (modes[i].equalsIgnoreCase(v)) {
                idx = i;
                value = modes[i];
                return;
            }
        }
    }

    public void cycle(int dir) {
        idx = Math.floorMod(idx + dir, modes.length);
        value = modes[idx];
    }

    public boolean is(String m) { return value != null && value.equalsIgnoreCase(m); }
    public int index() { return idx; }

    @Override public JsonElement toJson() { return new JsonPrimitive(value); }
    @Override public void fromJson(JsonElement e) { set(e.getAsString()); }
    @Override public String display() { return value; }
}
