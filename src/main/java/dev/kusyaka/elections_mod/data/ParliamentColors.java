package dev.kusyaka.elections_mod.data;

/** Stable palette used by parties in the parliamentary chamber. The index is saved, not the RGB value. */
public final class ParliamentColors {
    private static final int[] COLORS = {
            0xFF4EA5D9, 0xFFE16A6A, 0xFF70B77E, 0xFFB18BD2,
            0xFFE1B85A, 0xFF56B8AE, 0xFFCE83B5, 0xFF9AA7B5,
            0xFFE58B4C, 0xFF8799E3, 0xFFB5A642, 0xFF6FA1A1
    };

    private ParliamentColors() {}

    public static int size() { return COLORS.length; }
    public static int color(int index) { return COLORS[Math.floorMod(index, COLORS.length)]; }
}
