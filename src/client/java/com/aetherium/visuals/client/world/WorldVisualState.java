package com.aetherium.visuals.client.world;

/** Client-side theme received from the AETHERIUM Paper world plugin. */
public final class WorldVisualState {
    public static final byte VANILLA = 0;
    public static final byte CELESTIAL = 1;
    public static final byte DRACONIC = 2;

    private static volatile byte currentTheme = VANILLA;

    private WorldVisualState() {
    }

    public static void setTheme(byte theme) {
        currentTheme = switch (theme) {
            case CELESTIAL, DRACONIC -> theme;
            default -> VANILLA;
        };
    }

    public static void reset() {
        currentTheme = VANILLA;
    }

    public static boolean isCelestial() {
        return currentTheme == CELESTIAL;
    }

    public static boolean isDraconic() {
        return currentTheme == DRACONIC;
    }
}
