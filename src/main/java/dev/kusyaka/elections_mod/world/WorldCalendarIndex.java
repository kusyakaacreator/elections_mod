package dev.kusyaka.elections_mod.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.LinkedHashSet;
import java.util.Set;

/** Persistent index of independently saved country calendars sharing the same configured time speed. */
public final class WorldCalendarIndex extends SavedData {
    private static final String DATA_NAME = "elections_mod_calendar_index";
    private final Set<String> nations = new LinkedHashSet<>();

    public static WorldCalendarIndex get(Level level) {
        if (!(level instanceof ServerLevel serverLevel)) {
            throw new IllegalStateException("Calendar index is only available on the server");
        }
        return serverLevel.getServer().overworld().getDataStorage()
                .computeIfAbsent(WorldCalendarIndex::load, WorldCalendarIndex::new, DATA_NAME);
    }

    public static WorldCalendarIndex load(CompoundTag tag) {
        WorldCalendarIndex index = new WorldCalendarIndex();
        ListTag list = tag.getList("nations", 8);
        for (int i = 0; i < list.size(); i++) {
            String nation = list.getString(i);
            try {
                String normalized = NationCalendarKey.normalizeNation(nation);
                if (!"UNASSIGNED".equals(normalized)) index.nations.add(normalized);
            } catch (IllegalArgumentException ignored) {
                // Ignore stale/corrupt country IDs instead of creating a shared fallback calendar.
            }
        }
        return index;
    }

    public void register(String nation) {
        String normalized = NationCalendarKey.normalizeNation(nation);
        if (!"UNASSIGNED".equals(normalized) && nations.add(normalized)) setDirty();
    }

    public Set<String> nations() {
        return Set.copyOf(nations);
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        nations.stream().sorted().forEach(nation -> list.add(StringTag.valueOf(nation)));
        tag.put("nations", list);
        return tag;
    }
}
