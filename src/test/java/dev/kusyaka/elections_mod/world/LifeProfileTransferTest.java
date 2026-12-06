package dev.kusyaka.elections_mod.world;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LifeProfileTransferTest {
    @Test void ordinaryDeathRestoresProfileAndSettings() {
        CompoundTag profile = new CompoundTag();
        profile.putBoolean("complete", true);
        profile.putBoolean("npcsEnabled", false);
        profile.putBoolean("aiVotesEnabled", false);
        profile.putInt("age", 42);
        assertTrue(LifeProfileTransfer.shouldRestore(profile, true));
        CompoundTag restored = LifeProfileTransfer.copyForRespawn(profile);
        assertFalse(restored.getBoolean("npcsEnabled"));
        assertFalse(restored.getBoolean("aiVotesEnabled"));
        assertEquals(42, restored.getInt("age"));
    }
    @Test void specialDeathsDoNotRestoreThePreviousLife() {
        for (String cause : new String[]{"old_age", "illness", "injury", "political_assassination"}) {
            CompoundTag profile = new CompoundTag();
            profile.putBoolean("complete", true);
            profile.putString("specialDeathCause", cause);
            assertFalse(LifeProfileTransfer.shouldRestore(profile, true), cause);
        }
        CompoundTag markedSpecialDeath = new CompoundTag();
        markedSpecialDeath.putBoolean("complete", true);
        markedSpecialDeath.putBoolean("lifeEndedBySpecialDeath", true);
        assertFalse(LifeProfileTransfer.shouldRestore(markedSpecialDeath, true));
        CompoundTag retired = new CompoundTag();
        retired.putBoolean("complete", true);
        retired.putBoolean("retired", true);
        assertFalse(LifeProfileTransfer.shouldRestore(retired, true));
    }
    @Test void nonDeathCloneDoesNotTransferTheProfile() {
        CompoundTag profile = new CompoundTag();
        profile.putBoolean("complete", true);
        assertFalse(LifeProfileTransfer.shouldRestore(profile, false));
    }
}
