package dev.kusyaka.elections_mod;

import dev.kusyaka.elections_mod.data.PoliticalData;
import dev.kusyaka.elections_mod.network.ModNetwork;
import dev.kusyaka.elections_mod.network.ModNetwork.OpenSetupS2CPacket;
import dev.kusyaka.elections_mod.network.ModNetwork.WorldSyncS2CPacket;
import dev.kusyaka.elections_mod.world.WorldCalendar;
import dev.kusyaka.elections_mod.world.LifeProfileTransfer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class CommonEvents {
    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        CompoundTag persistentProfile = player.getPersistentData().getCompound("elections_mod_profile");
        WorldCalendar legacyCalendar = WorldCalendar.get(player.level());
        CompoundTag legacyStored = legacyCalendar.playerProfile(player.getUUID());
        CompoundTag selected = persistentProfile.getBoolean("complete") ? persistentProfile
                : legacyStored.getBoolean("complete") ? legacyStored : new CompoundTag();

        WorldCalendar calendar;
        if (selected.getBoolean("complete") && !selected.getString("nation").isBlank()) {
            calendar = WorldCalendar.get(player.level(), selected.getString("nation"));
            if (!calendar.hasPlayerProfile(player.getUUID())) {
                calendar.setPlayerProfile(player.getUUID(), selected, false);
            }
        } else {
            calendar = legacyCalendar;
        }

        CompoundTag storedProfile = calendar.playerProfile(player.getUUID());
        if (storedProfile.getBoolean("retired")) {
            player.getPersistentData().put("elections_mod_profile", storedProfile);
        } else if (storedProfile.getBoolean("complete")) {
            if (!storedProfile.contains("age")) storedProfile.putInt("age", 35);
            if (!storedProfile.contains("governmentSystem")) {
                storedProfile.putString("governmentSystem", "presidential_parliamentary");
            }
            player.getPersistentData().put("elections_mod_profile", storedProfile);
            calendar.setPlayerProfile(player.getUUID(), storedProfile);
        } else {
            CompoundTag legacyProfile = player.getPersistentData().getCompound("elections_mod_profile");
            if (legacyProfile.getBoolean("complete")) {
                if (!legacyProfile.contains("age")) legacyProfile.putInt("age", 35);
                if (!legacyProfile.contains("governmentSystem")) {
                    legacyProfile.putString("governmentSystem", "presidential_parliamentary");
                }
                calendar = WorldCalendar.get(player.level(), legacyProfile.getString("nation"));
                calendar.setPlayerProfile(player.getUUID(), legacyProfile);
                player.getPersistentData().put("elections_mod_profile", legacyProfile);
            }
        }

        if (player.getPersistentData().getCompound("elections_mod_profile").getBoolean("complete")) {
            calendar = WorldCalendar.getForPlayer(player);
            CompoundTag canonicalProfile = calendar.playerProfile(player.getUUID());
            if (canonicalProfile.getBoolean("complete")) {
                player.getPersistentData().put("elections_mod_profile", canonicalProfile.copy());
            }
            calendar.ensurePoliticalRoster(player);
            calendar.notifyMissedExecutiveElection(player);
        }

        player.refreshTabListName();
        CompoundTag currentProfile = player.getPersistentData().getCompound("elections_mod_profile");
        ModNetwork.sendToPlayer(player, new WorldSyncS2CPacket(calendar.formattedDate(), calendar.speed(),
                calendar.electionActive(), calendar.secondRound(), calendar.electionTicks(), calendar.candidates(),
                calendar.nextElectionDate(), calendar.daysUntilElection(), calendar.electionInviteTicks(),
                calendar.playerHoldsOffice(player.getUUID()), calendar.hasVoted(player.getUUID()),
                calendar.officeRoleForPlayer(player), currentProfile.getString("name"),
                currentProfile.getInt("age"), currentProfile.getBoolean("female"),
                calendar.rating(player.getUUID()), calendar.parliamentSeatCount(),
                currentProfile.getString("portrait"), currentProfile.getString("ideology"),
                currentProfile.getString("party"), calendar.yugoslaviaSplit(), calendar.npcsEnabled(), calendar.aiVotesEnabled()));
        calendar.sendParliamentState(player);
        calendar.sendReferendumIfEligible(player);
        calendar.sendAutonomyState(player, true);
        if (!currentProfile.getBoolean("complete")) {
            ModNetwork.sendToPlayer(player, new OpenSetupS2CPacket(!storedProfile.getBoolean("retired")));
        } else {
            calendar.sendPendingDecisions(player);
        }
    }

    @SubscribeEvent
    public void onTabListNameFormat(PlayerEvent.TabListNameFormat event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        CompoundTag profile = WorldCalendar.getForPlayer(player).playerProfile(player.getUUID());
        if (!profile.getBoolean("complete")) return;

        final PoliticalData.Nation nation;
        try {
            nation = PoliticalData.Nation.valueOf(profile.getString("nation"));
        } catch (IllegalArgumentException exception) {
            return;
        }

        Component originalName = event.getDisplayName();
        if (originalName == null) originalName = player.getDisplayName();
        // Minecraft's tab-list name component cannot blit arbitrary PNG textures.
        // Use the localized nation label here; actual flags are rendered from their
        // individual 96x64 PNG files in the character creator and nation picker.
        Component nationLabel = Component.translatable("nation.elections_mod."
                + nation.name().toLowerCase(java.util.Locale.ROOT)).withStyle(ChatFormatting.GRAY);
        Component prefix = Component.empty()
                .append(Component.literal("[").withStyle(ChatFormatting.DARK_GRAY))
                .append(nationLabel)
                .append(Component.literal("] ").withStyle(ChatFormatting.DARK_GRAY));
        event.setDisplayName(Component.empty().append(prefix).append(originalName));
    }


    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()
                || !(event.getOriginal() instanceof ServerPlayer original)
                || !(event.getEntity() instanceof ServerPlayer replacement)) return;

        CompoundTag profile = original.getPersistentData().getCompound("elections_mod_profile");
        if (!profile.getBoolean("complete")) {
            // Older saves may keep the canonical profile only in SavedData.
            profile = WorldCalendar.getForPlayer(original).playerProfile(original.getUUID());
        }
        if (!LifeProfileTransfer.shouldRestore(profile, true)) return;

        CompoundTag restored = LifeProfileTransfer.copyForRespawn(profile);
        replacement.getPersistentData().put("elections_mod_profile", restored.copy());
        WorldCalendar.get(replacement.level(), restored.getString("nation"))
                .persistPlayerProfile(replacement.getUUID(), restored);
    }

    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        WorldCalendar.stopWatching(player);
        CompoundTag profile = player.getPersistentData().getCompound("elections_mod_profile");
        if (profile.getBoolean("complete")) {
            WorldCalendar.getForPlayer(player).persistPlayerProfile(player.getUUID(), profile);
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        net.minecraft.server.MinecraftServer server = event.getServer();
        net.minecraft.server.level.ServerLevel overworld = server.overworld();
        for (WorldCalendar calendar : WorldCalendar.getAll(overworld)) calendar.tick(overworld);
    }
}
