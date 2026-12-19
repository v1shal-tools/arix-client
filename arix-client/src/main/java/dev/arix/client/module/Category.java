package dev.arix.client.module;

public enum Category {
    HUD("HUD"), UTILITY("Utility"), VISUAL("Visual"), OPTIMIZATION("Optimization");

    public final String label;
    Category(String label) { this.label = label; }
}
