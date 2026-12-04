package dev.kusyaka.elections_mod;

import dev.kusyaka.elections_mod.network.ModNetwork;
import dev.kusyaka.elections_mod.network.ModNetwork.OpenSetupS2CPacket;
import dev.kusyaka.elections_mod.network.ModNetwork.WorldSyncS2CPacket;
import dev.kusyaka.elections_mod.world.WorldCalendar;
import net.minecraft.server.level.ServerPlayer;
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
        if (storedProfile.getInt("prPendingCount") > 0) {
            storedProfile.putBoolean("prPromptSent", false);
            calendar.setPlayerProfile(player.getUUID(), storedProfile);
            player.getPersistentData().put("elections_mod_profile", storedProfile.copy());
        }
        if (player.getPersistentData().getCompound("elections_mod_profile").getBoolean("complete")) {
            calendar.ensurePoliticalRoster(player);
        }
        ModNetwork.sendToPlayer(player, new WorldSyncS2CPacket(calendar.formattedDate(), calendar.speed(),
                calendar.electionActive(), calendar.secondRound(), calendar.electionTicks(), calendar.candidates(),
                calendar.nextElectionDate(), calendar.daysUntilElection(), calendar.electionInviteTicks(),
                calendar.playerHoldsOffice(player.getUUID()), calendar.hasVoted(player.getUUID()),
                calendar.officeRole(), player.getPersistentData().getCompound("elections_mod_profile").getString("name"),
                player.getPersistentData().getCompound("elections_mod_profile").getInt("age"),
                player.getPersistentData().getCompound("elections_mod_profile").getBoolean("female"),
                calendar.rating(player.getUUID()), calendar.parliamentSeatCount(),
                player.getPersistentData().getCompound("elections_mod_profile").getString("portrait"), calendar.yugoslaviaSplit()));
        calendar.sendParliamentState(player);
        calendar.sendReferendumIfEligible(player);
        if (!player.getPersistentData().getCompound("elections_mod_profile").getBoolean("complete")) {
            ModNetwork.sendToPlayer(player, new OpenSetupS2CPacket(!storedProfile.getBoolean("retired")));
        } else {
            calendar.sendPendingDecisions(player);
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
