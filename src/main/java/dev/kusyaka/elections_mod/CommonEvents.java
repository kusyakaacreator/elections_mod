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
        ModNetwork.sendToPlayer(player, new WorldSyncS2CPacket(calendar.formattedDate(), calendar.speed(),
                calendar.electionActive(), calendar.secondRound(), calendar.electionTicks(), calendar.candidates(),
                calendar.nextElectionDate(), calendar.daysUntilElection(), calendar.playerHoldsOffice()));
        if (!player.getPersistentData().getCompound("elections_mod_profile").getBoolean("complete")) {
            ModNetwork.sendToPlayer(player, new OpenSetupS2CPacket());
        }
    }

    @SubscribeEvent
    public void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof net.minecraft.server.level.ServerLevel level
                && level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)) {
            WorldCalendar.get(level).tick(level);
        }
    }
}
