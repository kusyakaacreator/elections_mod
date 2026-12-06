package dev.kusyaka.elections_mod.world;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class NationCalendarIsolationTest {
    @Test
    void differentCountriesNeverShareSavedElectionCalendarKeys() {
        String finland = NationCalendarKey.storageKey("FINLAND");
        String barbados = NationCalendarKey.storageKey("BARBADOS");

        assertNotEquals(finland, barbados);
        assertEquals("elections_mod_calendar_finland", finland);
        assertEquals("elections_mod_calendar_barbados", barbados);
        assertNotEquals(NationCalendarKey.LEGACY_KEY, finland);
        assertNotEquals(NationCalendarKey.LEGACY_KEY, barbados);
    }

    @Test
    void sameCountryPlayersResolveToOneSharedNationalElectionCalendar() {
        assertEquals(NationCalendarKey.storageKey("FINLAND"),
                NationCalendarKey.storageKey("finland"));
        assertEquals(NationCalendarKey.storageKey("BARBADOS"),
                NationCalendarKey.storageKey("Barbados"));
    }

    @Test
    void activeCountryIndexPersistsIndependentCalendars() {
        WorldCalendarIndex index = WorldCalendarIndex.load(new CompoundTag());
        index.register("FINLAND");
        index.register("BARBADOS");
        index.register("FINLAND");

        WorldCalendarIndex restored = WorldCalendarIndex.load(index.save(new CompoundTag()));
        assertEquals(Set.of("FINLAND", "BARBADOS"), restored.nations());
    }

    @Test
    void savedElectionCompletionFlagStaysInsideItsOwnCountryTag() {
        CompoundTag finlandTag = new CompoundTag();
        finlandTag.putString("calendarNationKey", "FINLAND");
        finlandTag.putString("politicalRosterNation", "FINLAND");
        finlandTag.putBoolean("hasElectionCompleted", true);

        CompoundTag barbadosTag = new CompoundTag();
        barbadosTag.putString("calendarNationKey", "BARBADOS");
        barbadosTag.putString("politicalRosterNation", "BARBADOS");
        barbadosTag.putBoolean("hasElectionCompleted", false);

        CompoundTag finlandSaved = WorldCalendar.load(finlandTag).save(new CompoundTag());
        CompoundTag barbadosSaved = WorldCalendar.load(barbadosTag).save(new CompoundTag());

        assertEquals("FINLAND", finlandSaved.getString("calendarNationKey"));
        assertEquals("BARBADOS", barbadosSaved.getString("calendarNationKey"));
        assertTrue(finlandSaved.getBoolean("hasElectionCompleted"));
        assertFalse(barbadosSaved.getBoolean("hasElectionCompleted"));
    }

    @Test
    void invalidNationCannotFallBackToAnotherCountryCalendar() {
        assertThrows(IllegalArgumentException.class, () -> NationCalendarKey.storageKey("FINLAND_OR_BARbADOS"));
        assertEquals(NationCalendarKey.LEGACY_KEY, NationCalendarKey.storageKey(""));
    }
}
