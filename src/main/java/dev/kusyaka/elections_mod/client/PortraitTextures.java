package dev.kusyaka.elections_mod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import java.util.UUID;

/** Resolves portrait textures and renders player skins as a head-only crop. */
public final class PortraitTextures {
    private PortraitTextures() {}

    private static ResourceLocation playerSkinLocation(String id) {
        if (id == null) return null;
        Minecraft minecraft = Minecraft.getInstance();
        if ("player_skin".equals(id)) {
            return minecraft.player == null ? null : minecraft.player.getSkinTextureLocation();
        }
        if (!id.startsWith("player_skin:")) return null;
        try {
            UUID owner = UUID.fromString(id.substring("player_skin:".length()));
            if (minecraft.getConnection() != null) {
                PlayerInfo info = minecraft.getConnection().getPlayerInfo(owner);
                if (info != null) return info.getSkinLocation();
            }
            if (minecraft.level != null) {
                Player skinOwner = minecraft.level.getPlayerByUUID(owner);
                if (skinOwner instanceof net.minecraft.client.player.AbstractClientPlayer clientSkinOwner) {
                    return clientSkinOwner.getSkinTextureLocation();
                }
            }
        } catch (IllegalArgumentException ignored) { }
        return null;
    }

    public static ResourceLocation location(String id, boolean female) {
        ResourceLocation skin = playerSkinLocation(id);
        if (skin != null) return skin;
        if (id == null || !id.matches("[a-z0-9_]{1,48}")) {
            return new ResourceLocation("elections_mod", female
                    ? "textures/gui/portraits/woman30_40.png" : "textures/gui/portraits/man30_40.png");
        }
        return new ResourceLocation("elections_mod", "textures/gui/portraits/" + id + ".png");
    }

    /** Draws a normal 210x210 portrait or just the face + hat overlay from a Minecraft skin. */
    public static void blit(GuiGraphics graphics, String id, boolean female,
                            int x, int y, int width, int height) {
        ResourceLocation skin = playerSkinLocation(id);
        if (skin != null) {
            graphics.blit(skin, x, y, width, height, 8, 8, 8, 8, 64, 64);
            graphics.blit(skin, x, y, width, height, 40, 8, 8, 8, 64, 64);
            return;
        }
        graphics.blit(location(id, female), x, y, width, height, 0, 0, 210, 210, 210, 210);
    }
}
