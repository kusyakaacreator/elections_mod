package dev.kusyaka.elections_mod.data;

/** Stable palette used by parties in the parliamentary chamber. The index is saved, not the RGB value. */
public final class ParliamentColors {
    private static final int[] COLORS = {
            0xFF4EA5D9, 0xFFE16A6A, 0xFF70B77E, 0xFFB18BD2,
            0xFFE1B85A, 0xFF56B8AE, 0xFFCE83B5, 0xFF9AA7B5,
            0xFFE58B4C, 0xFF8799E3, 0xFFB5A642, 0xFF6FA1A1,
            0xFF5C78B8, 0xFFB85C5C, 0xFF62A68A, 0xFF9B6BC1,
            0xFFD08B35, 0xFF3F9CA6, 0xFFCA6E91, 0xFF7D8B4A,
            0xFF5B8CBA, 0xFFAC7945, 0xFF668B55, 0xFF8D6F9D
    };

    private ParliamentColors() {}

    public static int size() { return COLORS.length; }
    public static int color(int index) { return COLORS[Math.floorMod(index, COLORS.length)]; }
}
