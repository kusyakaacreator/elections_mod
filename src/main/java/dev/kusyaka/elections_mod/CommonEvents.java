package dev.kusyaka.elections_mod;

import dev.kusyaka.elections_mod.client.NationFlags;
import dev.kusyaka.elections_mod.data.PoliticalData;
import dev.kusyaka.elections_mod.network.ModNetwork;
import dev.kusyaka.elections_mod.network.ModNetwork.OpenSetupS2CPacket;
import dev.kusyaka.elections_mod.network.ModNetwork.WorldSyncS2CPacket;
import dev.kusyaka.elections_mod.world.WorldCalendar;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class CommonEvents {
    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        WorldCalendar calendar = WorldCalendar.get(player.level());
        var storedProfile = calendar.playerProfile(player.getUUID());
        if (storedProfile.getBoolean("retired")) {
            player.getPersistentData().put("elections_mod_profile", storedProfile);
        } else if (storedProfile.getBoolean("complete")) {
            if (!storedProfile.contains("age")) storedProfile.putInt("age", 35);
            if (!storedProfile.contains("governmentSystem")) storedProfile.putString("governmentSystem", "presidential_parliamentary");
            player.getPersistentData().put("elections_mod_profile", storedProfile);
            calendar.setPlayerProfile(player.getUUID(), storedProfile);
        } else {
            var legacyProfile = player.getPersistentData().getCompound("elections_mod_profile");
            if (legacyProfile.getBoolean("complete")) {
                if (!legacyProfile.contains("age")) legacyProfile.putInt("age", 35);
                if (!legacyProfile.contains("governmentSystem")) legacyProfile.putString("governmentSystem", "presidential_parliamentary");
                calendar.setPlayerProfile(player.getUUID(), legacyProfile);
                player.getPersistentData().put("elections_mod_profile", legacyProfile);
            }
        }
        if (player.getPersistentData().getCompound("elections_mod_profile").getBoolean("complete")) {
            // Reconcile the player file with canonical world-saved profile data after loading.
            CompoundTag canonicalProfile = calendar.playerProfile(player.getUUID());
            if (canonicalProfile.getBoolean("complete")) {
                player.getPersistentData().put("elections_mod_profile", canonicalProfile.copy());
            }
            calendar.ensurePoliticalRoster(player);
            calendar.notifyMissedExecutiveElection(player);
        }
        player.refreshTabListName();
        ModNetwork.sendToPlayer(player, new WorldSyncS2CPacket(calendar.formattedDate(), calendar.speed(),
                calendar.electionActive(), calendar.secondRound(), calendar.electionTicks(), calendar.candidates(),
                calendar.nextElectionDate(), calendar.daysUntilElection(), calendar.electionInviteTicks(),
                calendar.playerHoldsOffice(player.getUUID()), calendar.hasVoted(player.getUUID()),
                calendar.officeRole(), player.getPersistentData().getCompound("elections_mod_profile").getString("name"),
                player.getPersistentData().getCompound("elections_mod_profile").getInt("age"),
                player.getPersistentData().getCompound("elections_mod_profile").getBoolean("female"),
                calendar.rating(player.getUUID()), calendar.parliamentSeatCount(),
                player.getPersistentData().getCompound("elections_mod_profile").getString("portrait"),
                player.getPersistentData().getCompound("elections_mod_profile").getString("ideology"),
                player.getPersistentData().getCompound("elections_mod_profile").getString("party"), calendar.yugoslaviaSplit()));
        calendar.sendParliamentState(player);
        calendar.sendReferendumIfEligible(player);
        calendar.sendAutonomyState(player, true);
        if (!player.getPersistentData().getCompound("elections_mod_profile").getBoolean("complete")) {
            ModNetwork.sendToPlayer(player, new OpenSetupS2CPacket(!storedProfile.getBoolean("retired")));
        } else {
            calendar.sendPendingDecisions(player);
        }
    }


    @SubscribeEvent
    public void onTabListNameFormat(PlayerEvent.TabListNameFormat event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        CompoundTag profile = WorldCalendar.get(player.level()).playerProfile(player.getUUID());
        if (!profile.getBoolean("complete")) return;

        final PoliticalData.Nation nation;
        try {
            nation = PoliticalData.Nation.valueOf(profile.getString("nation"));
        } catch (IllegalArgumentException exception) {
            return;
        }

        Component originalName = event.getDisplayName();
        if (originalName == null) originalName = player.getDisplayName();
        Component flag = Component.literal(String.valueOf(NationFlags.tabGlyph(nation)))
                .withStyle(style -> style.withFont(NationFlags.tabFont()));
        event.setDisplayName(Component.empty().append(flag).append(Component.literal(" ")).append(originalName));
    }

    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        CompoundTag profile = player.getPersistentData().getCompound("elections_mod_profile");
        if (profile.getBoolean("complete")) {
            WorldCalendar.get(player.level()).persistPlayerProfile(player.getUUID(), profile);
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        net.minecraft.server.MinecraftServer server = event.getServer();
        net.minecraft.server.level.ServerLevel overworld = server.overworld();
        WorldCalendar.get(overworld).tick(overworld);
    }
}
