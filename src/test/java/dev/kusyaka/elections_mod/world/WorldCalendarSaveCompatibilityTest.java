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
    void countryCalendarsRepairNpcLeadersPreviouslyMislabeledAsRussian() {
        PoliticalData.Nation[] countries = {
                PoliticalData.Nation.ALBANIA, PoliticalData.Nation.BULGARIA,
                PoliticalData.Nation.ROMANIA, PoliticalData.Nation.HUNGARY,
                PoliticalData.Nation.CZECHIA, PoliticalData.Nation.SLOVAKIA,
                PoliticalData.Nation.POLAND, PoliticalData.Nation.SERBIA
        };
        for (PoliticalData.Nation country : countries) {
            String oldName = "Иван Иванов";
            String partyId = "legacy_party:" + country.name().toLowerCase(java.util.Locale.ROOT);
            UUID leaderId = UUID.nameUUIDFromBytes(partyId.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            UUID playerId = UUID.nameUUIDFromBytes(("player:" + partyId).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            CompoundTag legacy = new CompoundTag();
            legacy.putString("calendarNationKey", country.name());
            legacy.putString("politicalRosterNation", country.name().toLowerCase(java.util.Locale.ROOT));

            CompoundTag profile = new CompoundTag();
            profile.putBoolean("complete", true);
            profile.putString("nation", " " + country.name().toLowerCase(java.util.Locale.ROOT) + " ");
            profile.putBoolean("female", false);
            profile.putInt("age", 35);
            profile.putInt("rating", 50);
            profile.putString("ideology", PoliticalData.ideologies(country).get(0));
            CompoundTag profiles = new CompoundTag();
            profiles.put(playerId.toString(), profile);
            legacy.put("playerProfiles", profiles);

            CompoundTag leader = new CompoundTag();
            leader.putUUID("id", leaderId);
            leader.putString("nation", PoliticalData.Nation.RUSSIA.name());
            leader.putString("name", oldName);
            leader.putString("ideology", PoliticalData.ideologies(country).get(0));
            leader.putString("party", partyId);
            leader.putBoolean("female", false);
            leader.putInt("age", 42);
            leader.putInt("retirementAge", 68);
            leader.putString("nextBirthday", "2027-01-01");
            net.minecraft.nbt.ListTag leaders = new net.minecraft.nbt.ListTag();
            leaders.add(leader);
            legacy.put("botLeaders", leaders);

            CompoundTag party = new CompoundTag();
            party.putString("id", partyId);
            party.putString("leader", oldName);
            party.putString("founder", oldName);
            party.putString("foundingMembers", oldName + ", Another Person");
            party.putString("leaderPortrait", "");
            party.putBoolean("leaderFemale", false);
            party.putInt("leaderAge", 42);
            party.putBoolean("playerParty", false);
            party.putInt("parliamentColor", 0);
            net.minecraft.nbt.ListTag parties = new net.minecraft.nbt.ListTag();
            parties.add(party);
            legacy.put("politicalParties", parties);

            CompoundTag candidate = new CompoundTag();
            candidate.putUUID("id", leaderId);
            candidate.putString("name", oldName);
            candidate.putString("ideology", PoliticalData.ideologies(country).get(0));
            candidate.putString("party", partyId);
            candidate.putBoolean("female", false);
            candidate.putInt("age", 42);
            candidate.putDouble("support", 0);
            candidate.putDouble("appeal", 1);
            candidate.putBoolean("player", false);
            candidate.putString("playerUuid", "");
            candidate.putString("portrait", "");
            net.minecraft.nbt.ListTag candidates = new net.minecraft.nbt.ListTag();
            candidates.add(candidate);
            legacy.put("candidates", candidates);

            CompoundTag saved = WorldCalendar.load(legacy).save(new CompoundTag());
            assertEquals(country.name(), saved.getString("politicalRosterNation"), country.name());
            CompoundTag migratedProfile = saved.getCompound("playerProfiles").getCompound(playerId.toString());
            assertEquals(country.name(), migratedProfile.getString("nation"), country.name());

            CompoundTag migratedLeader = saved.getList("botLeaders", 10).getCompound(0);
            assertEquals(country.name(), migratedLeader.getString("nation"), country.name());
            String[] nameParts = migratedLeader.getString("name").split(" ", 2);
            assertEquals(2, nameParts.length, country.name() + " NPC name should contain given name and surname");
            assertTrue(PoliticalData.names(country, PoliticalData.Gender.MALE).contains(nameParts[0]),
                    country.name() + " NPC given name must come from its national pool: " + migratedLeader.getString("name"));
            assertTrue(PoliticalData.surnames(country, PoliticalData.Gender.MALE).contains(nameParts[1]),
                    country.name() + " NPC surname must come from its national pool: " + migratedLeader.getString("name"));

            CompoundTag migratedParty = saved.getList("politicalParties", 10).getCompound(0);
            assertEquals(migratedLeader.getString("name"), migratedParty.getString("leader"));
            assertEquals(migratedLeader.getString("name"), migratedParty.getString("founder"));
            assertEquals(migratedLeader.getString("name"), saved.getList("candidates", 10).getCompound(0).getString("name"));
        }
    }



    @Test
    void legacyCountryRosterRepairsRussianNpcWithoutCalendarNationKey() {
        PoliticalData.Nation country = PoliticalData.Nation.ALBANIA;
        CompoundTag legacy = new CompoundTag();
        legacy.putString("date", "2024-01-01");
        // Older saves may not have calendarNationKey, but still have the roster country.
        legacy.putString("politicalRosterNation", " albania ");

        CompoundTag leader = new CompoundTag();
        leader.putUUID("id", UUID.nameUUIDFromBytes("legacy-albanian-npc".getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        leader.putString("nation", PoliticalData.Nation.RUSSIA.name());
        leader.putString("name", "Иван Иванов");
        leader.putString("ideology", PoliticalData.ideologies(country).get(0));
        leader.putString("party", "legacy_albanian_party");
        leader.putBoolean("female", false);
        leader.putInt("age", 42);
        net.minecraft.nbt.ListTag leaders = new net.minecraft.nbt.ListTag();
        leaders.add(leader);
        legacy.put("botLeaders", leaders);

        CompoundTag saved = WorldCalendar.load(legacy).save(new CompoundTag());
        CompoundTag repaired = saved.getList("botLeaders", 10).getCompound(0);
        assertEquals(country.name(), saved.getString("politicalRosterNation"));
        assertEquals(country.name(), repaired.getString("nation"));
        String[] parts = repaired.getString("name").split(" ", 2);
        assertEquals(2, parts.length);
        assertTrue(PoliticalData.names(country, PoliticalData.Gender.MALE).contains(parts[0]));
        assertTrue(PoliticalData.surnames(country, PoliticalData.Gender.MALE).contains(parts[1]));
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