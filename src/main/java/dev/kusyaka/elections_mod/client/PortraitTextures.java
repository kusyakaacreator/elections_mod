package dev.kusyaka.elections_mod.client;

import net.minecraft.resources.ResourceLocation;

public final class PortraitTextures {
    private PortraitTextures() {}

    public static ResourceLocation location(String id, boolean female) {
        if (id == null || !id.matches("[a-z0-9_]{1,48}")) {
            return new ResourceLocation("elections_mod", female
                    ? "textures/gui/portraits/woman30_40.png" : "textures/gui/portraits/man30_40.png");
        }
        return new ResourceLocation("elections_mod", "textures/gui/portraits/" + id + ".png");
    }
}
