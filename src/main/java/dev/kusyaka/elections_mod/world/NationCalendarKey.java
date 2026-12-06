package dev.kusyaka.elections_mod.world;

import dev.kusyaka.elections_mod.data.PoliticalData;

import java.util.Locale;

/** Stable and validated SavedData key for one country's political calendar. */
public final class NationCalendarKey {
    public static final String LEGACY_KEY = "elections_mod_calendar";
    private static final String COUNTRY_PREFIX = LEGACY_KEY + "_";

    private NationCalendarKey() {}

    /**
     * Normalizes a stored country enum name. Blank or missing profiles use the legacy,
     * unassigned calendar; unknown country IDs are rejected instead of sharing state.
     */
    public static String normalizeNation(String nation) {
        if (nation == null || nation.isBlank()) return "UNASSIGNED";
        String normalized = nation.trim().toUpperCase(Locale.ROOT);
        if ("UNASSIGNED".equals(normalized)) return normalized;
        try {
            return PoliticalData.Nation.valueOf(normalized).name();
        } catch (IllegalArgumentException invalidNation) {
            throw new IllegalArgumentException("Unknown country calendar: " + nation, invalidNation);
        }
    }

    /** The legacy calendar is never reused for a real country's election cycle. */
    public static String storageKey(String nation) {
        String normalized = normalizeNation(nation);
        return "UNASSIGNED".equals(normalized)
                ? LEGACY_KEY
                : COUNTRY_PREFIX + normalized.toLowerCase(Locale.ROOT);
    }
}
