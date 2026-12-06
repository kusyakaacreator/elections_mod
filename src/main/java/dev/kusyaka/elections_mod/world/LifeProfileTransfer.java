package dev.kusyaka.elections_mod.world;

import net.minecraft.nbt.CompoundTag;

/** Guards profile restoration when vanilla creates a replacement player after death. */
public final class LifeProfileTransfer {
    private LifeProfileTransfer() {}

    public static boolean shouldRestore(CompoundTag profile, boolean wasDeath) {
        return wasDeath && profile != null
                && profile.getBoolean("complete")
                && !profile.getBoolean("retired")
                && !profile.getBoolean("lifeEndedBySpecialDeath")
                && profile.getString("specialDeathCause").isBlank();
    }

    public static CompoundTag copyForRespawn(CompoundTag profile) {
        return profile == null ? new CompoundTag() : profile.copy();
    }
}
