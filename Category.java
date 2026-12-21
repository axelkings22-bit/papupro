package com.theking.client.module;

public enum Category {
    CLIENT("Cliente"),
    PERFORMANCE("Rendimiento"),
    HUD("HUD"),
    VISUALS("Visuales"),
    COSMETICS("Cosméticos");

    public final String label;
    Category(String label) { this.label = label; }
}
