package com.theking.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class NumberSetting extends Setting<Double> {
    public final double min, max, step;

    public NumberSetting(String name, double def, double min, double max, double step) {
        super(name, def);
        this.min = min;
        this.max = max;
        this.step = step;
    }

    @Override
    public void set(Double v) {
        double x = Math.max(min, Math.min(max, v));
        if (step > 0) x = Math.round(x / step) * step;
        // limpia ruido de coma flotante (0.30000000000000004)
        value = Math.round(x * 1000.0) / 1000.0;
    }

    public double asDouble() { return value; }
    public float asFloat() { return value.floatValue(); }
    public int asInt() { return (int) Math.round(value); }
    public double fraction() { return max == min ? 0 : (value - min) / (max - min); }

    @Override public JsonElement toJson() { return new JsonPrimitive(value); }
    @Override public void fromJson(JsonElement e) { set(e.getAsDouble()); }
    @Override public String display() {
        return step >= 1 ? String.valueOf(asInt()) : String.format(java.util.Locale.ROOT, "%.2f", value);
    }
}
