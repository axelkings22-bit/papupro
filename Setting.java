package com.theking.client.setting;

import com.google.gson.JsonElement;

public abstract class Setting<T> {
    public final String name;
    protected T value;
    protected final T def;

    protected Setting(String name, T def) {
        this.name = name;
        this.def = def;
        this.value = def;
    }

    public T get() { return value; }
    public void set(T v) { this.value = v; }

    public abstract JsonElement toJson();
    public abstract void fromJson(JsonElement e);
    /** Texto que se muestra en el menu. */
    public abstract String display();
}
