package dev.kusyaka.elections_mod.client;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import java.util.UUID;

public final class PortraitTextures {
    private PortraitTextures() {}

    public static ResourceLocation location(String id, boolean female) {
        if (id != null && id.startsWith("player_skin:")) {
            try {
                UUID owner = UUID.fromString(id.substring("player_skin:".length()));
                Minecraft minecraft = Minecraft.getInstance();
                // PlayerInfo remains available for connected players even when they are
                // in another dimension or outside the local entity-tracking distance.
                if (minecraft.getConnection() != null) {
                    net.minecraft.client.multiplayer.PlayerInfo info = minecraft.getConnection().getPlayerInfo(owner);
                    if (info != null) return info.getSkinLocation();
                }
                if (minecraft.level != null) {
                    net.minecraft.world.entity.player.Player skinOwner = minecraft.level.getPlayerByUUID(owner);
                    if (skinOwner instanceof net.minecraft.client.player.AbstractClientPlayer clientSkinOwner) {
                        return clientSkinOwner.getSkinTextureLocation();
                    }
                }
            } catch (IllegalArgumentException ignored) { }
        }
        if (id == null || !id.matches("[a-z0-9_]{1,48}")) {
            return new ResourceLocation("elections_mod", female
                    ? "textures/gui/portraits/woman30_40.png" : "textures/gui/portraits/man30_40.png");
        }
        return new ResourceLocation("elections_mod", "textures/gui/portraits/" + id + ".png");
    }
}
