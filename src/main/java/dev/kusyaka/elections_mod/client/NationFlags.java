package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.data.PoliticalData;
import net.minecraft.resources.ResourceLocation;

import java.util.Locale;

/** Resolves each country's standalone PNG flag texture. */
public final class NationFlags {
    private NationFlags() {}

    /**
     * Every selectable nation has its own image at
     * assets/elections_mod/textures/gui/flags/<nation_id>.png.
     * No bitmap-font atlas or sprite-sheet is used.
     */
    public static ResourceLocation location(PoliticalData.Nation nation) {
        if (nation == null) throw new IllegalArgumentException("Nation cannot be null");
        String id = nation.name().toLowerCase(Locale.ROOT);
        return new ResourceLocation("elections_mod", "textures/gui/flags/" + id + ".png");
    }
}
