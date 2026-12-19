package dev.suspicion.config;

public final class Style {
    public static final int[] PALETTE = {
            0xFFFFFFFF,
            0xFFB0B0B0,
            0xFFFF5555,
            0xFFFFA500,
            0xFFFFF000,
            0xFF55FF55,
            0xFF55FFFF,
            0xFF5599FF,
            0xFFB066FF,
            0xFFFF66CC
    };

    private static int index = 0;

    private Style() {
    }

    public static int accent() {
        return PALETTE[index];
    }

    public static int index() {
        return index;
    }

    public static void setIndex(int newIndex) {
        index = Math.floorMod(newIndex, PALETTE.length);
    }

    public static int translucentAccent(int alpha) {
        return (accent() & 0x00FFFFFF) | (alpha << 24);
    }
}
