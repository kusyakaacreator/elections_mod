package dev.kusyaka.elections_mod.data;

import java.util.HashSet;
import java.util.Set;

public final class ParliamentColorsTest {
    public static void main(String[] args) {
        if (ParliamentColors.size() < 20) throw new AssertionError("The palette must support all 20 configured parties");
        Set<Integer> colors = new HashSet<>();
        for (int i = 0; i < ParliamentColors.size(); i++) {
            if (!colors.add(ParliamentColors.color(i))) throw new AssertionError("Palette contains duplicate colors");
        }
        if (ParliamentColors.color(-1) != ParliamentColors.color(ParliamentColors.size() - 1)) {
            throw new AssertionError("Negative color indices must wrap safely");
        }
        if (ParliamentColors.color(ParliamentColors.size()) != ParliamentColors.color(0)) {
            throw new AssertionError("Color indices must wrap safely");
        }
    }
}
