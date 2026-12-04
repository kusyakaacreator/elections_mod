package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.data.PoliticalData;
import net.minecraft.resources.ResourceLocation;
import java.util.Locale;

/** Nation-flag textures used by the character creator and nation picker. */
public final class NationFlags {
    private NationFlags() {}
    public static ResourceLocation location(PoliticalData.Nation nation) {
        String id = nation == PoliticalData.Nation.BALTIC_STATES ? "estonia"
                : nation.name().toLowerCase(Locale.ROOT);
        return new ResourceLocation("elections_mod", "textures/gui/flags/" + id + ".png");
    }
}
