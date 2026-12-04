package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.data.PoliticalData;
import net.minecraft.resources.ResourceLocation;
import java.util.Locale;

/** Nation-flag textures used by the character creator and nation picker. */
public final class NationFlags {
    private static final ResourceLocation TAB_FONT = new ResourceLocation("elections_mod", "nation_flags");
    private static final int FIRST_TAB_GLYPH = 0xE000;

    private NationFlags() {}

    /**
     * Character rendered through the mod bitmap font in the multiplayer player list.
     * The font atlas is generated in the same stable order as PoliticalData.Nation.values().
     */
    public static char tabGlyph(PoliticalData.Nation nation) {
        return (char) (FIRST_TAB_GLYPH + nation.ordinal());
    }

    public static ResourceLocation tabFont() {
        return TAB_FONT;
    }

    public static ResourceLocation location(PoliticalData.Nation nation) {
        String id = switch (nation) {
            case BALTIC_STATES -> "estonia"; // legacy save compatibility
            case BELGIUM_FRENCH, BELGIUM_GERMAN -> "belgium_french";
            case LUXEMBOURG_FRENCH, LUXEMBOURG_GERMAN -> "luxembourg_french";
            case SWITZERLAND_FRENCH, SWITZERLAND_GERMAN -> "switzerland_french";
            default -> nation.name().toLowerCase(Locale.ROOT);
        };
        return new ResourceLocation("elections_mod", "textures/gui/flags/" + id + ".png");
    }
}
