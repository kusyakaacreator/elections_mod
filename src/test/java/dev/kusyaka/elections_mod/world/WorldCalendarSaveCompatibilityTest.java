package dev.kusyaka.elections_mod.world;

import dev.kusyaka.elections_mod.data.PoliticalData;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class WorldCalendarSaveCompatibilityTest {
    @Test
    void malformedLegacyCalendarDateAndUnsupportedSpeedAreRecovered() {
        CompoundTag legacy = new CompoundTag();
        legacy.putString("date", "not-a-date");
        legacy.putInt("speed", 99);
        legacy.putInt("dayTicks", 24_000);

        WorldCalendar calendar = WorldCalendar.load(legacy);
        assertEquals("01.01.2000", calendar.formattedDate());
        assertEquals(5, calendar.speed());
        CompoundTag saved = calendar.save(new CompoundTag());
        assertEquals(23, saved.getInt("calendarVersion"));
        assertEquals(199, saved.getInt("dayTicks"));
        assertEquals("2010-01-01", saved.getString("nextPartyFormationCheckDate"));
    }

    @Test
    void oldPlayerProfilesReceiveSafeDefaultsAndKeepTheirNation() {
        CompoundTag legacy = new CompoundTag();
        legacy.putString("date", "2020-02-03");
        CompoundTag profiles = new CompoundTag();
        CompoundTag profile = new CompoundTag();
        profile.putBoolean("complete", true);
        profile.putString("nation", PoliticalData.Nation.JAPAN.name());
        profile.putBoolean("female", false);
        profile.putInt("age", 0);
        profile.putInt("rating", 150);
        profile.putString("ideology", "not_a_real_ideology");
        profiles.put(UUID.fromString("00000000-0000-0000-0000-000000000123").toString(), profile);
        legacy.put("playerProfiles", profiles);

        WorldCalendar calendar = WorldCalendar.load(legacy);
        CompoundTag migrated = calendar.playerProfile(UUID.fromString("00000000-0000-0000-0000-000000000123"));
        assertEquals(PoliticalData.Nation.JAPAN.name(), migrated.getString("nation"));
        assertEquals(35, migrated.getInt("age"));
        assertEquals(100, migrated.getInt("rating"));
        assertTrue(migrated.getBoolean("newsNotifications"));
        assertEquals("parliamentary_presidential", migrated.getString("governmentSystem"));
        assertTrue(PoliticalData.ideologies(PoliticalData.Nation.JAPAN).contains(migrated.getString("ideology")));
        assertTrue(migrated.contains("nextBirthday"));
        assertTrue(migrated.contains("retirementAge"));
    }


    @Test
    void legacyNpcLeaderGetsSafeBirthdayAndRetirementFields() {
        CompoundTag legacy = new CompoundTag();
        legacy.putString("date", "2021-02-03");
        net.minecraft.nbt.ListTag leaders = new net.minecraft.nbt.ListTag();
        CompoundTag leader = new CompoundTag();
        leader.putString("nation", PoliticalData.Nation.JAPAN.name());
        leader.putString("nextBirthday", "broken-date");
        leader.putInt("age", 0);
        leaders.add(leader);
        legacy.put("botLeaders", leaders);

        WorldCalendar calendar = WorldCalendar.load(legacy);
        CompoundTag saved = calendar.save(new CompoundTag());
        CompoundTag migrated = saved.getList("botLeaders", 10).getCompound(0);
        assertEquals(45, migrated.getInt("age"));
        assertEquals(68, migrated.getInt("retirementAge"));
        assertEquals("2022-02-03", migrated.getString("nextBirthday"));
        assertTrue(PoliticalData.ideologies(PoliticalData.Nation.JAPAN).contains(migrated.getString("ideology")));
    }

    @Test
    void disconnectedPlayerSnapshotCanBeWrittenBackToWorldData() {
        UUID playerId = UUID.fromString("00000000-0000-0000-0000-000000000321");
        WorldCalendar calendar = WorldCalendar.load(new CompoundTag());
        CompoundTag profile = new CompoundTag();
        profile.putBoolean("complete", true);
        profile.putString("nation", PoliticalData.Nation.UKRAINE.name());
        profile.putInt("rating", 77);
        calendar.persistPlayerProfile(playerId, profile);

        CompoundTag saved = calendar.save(new CompoundTag());
        assertEquals(77, saved.getCompound("playerProfiles").getCompound(playerId.toString()).getInt("rating"));
    }

    @Test
    void pendingRunoffAndInaugurationDatesSurviveWorldSave() {
        CompoundTag tag = new CompoundTag();
        tag.putString("date", "2004-01-15");
        tag.putBoolean("secondRoundPending", true);
        tag.putString("secondRoundDate", "2004-01-22");
        tag.putBoolean("inaugurationPending", true);
        tag.putString("inaugurationDate", "2004-02-15");
        tag.putString("presidentElectUuid", "00000000-0000-0000-0000-000000000777");
        tag.putString("presidentElectName", "Test Candidate");
        tag.putString("presidentElectPartyId", "partyset:centrism:1");
        tag.putString("presidentElectRole", "president");

        WorldCalendar calendar = WorldCalendar.load(tag);
        CompoundTag saved = calendar.save(new CompoundTag());
        assertTrue(saved.getBoolean("secondRoundPending"));
        assertEquals("2004-01-22", saved.getString("secondRoundDate"));
        assertTrue(saved.getBoolean("inaugurationPending"));
        assertEquals("2004-02-15", saved.getString("inaugurationDate"));
        assertEquals("Test Candidate", saved.getString("presidentElectName"));
        assertEquals("partyset:centrism:1", saved.getString("presidentElectPartyId"));
    }

}