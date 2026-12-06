package dev.kusyaka.elections_mod.item;

import dev.kusyaka.elections_mod.network.ModNetwork;
import dev.kusyaka.elections_mod.world.WorldCalendar;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class PartiesItem extends Item {
    public PartiesItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            WorldCalendar calendar = WorldCalendar.getForPlayer(serverPlayer);
            calendar.ensurePoliticalRoster(serverPlayer);
            ModNetwork.sendToPlayer(serverPlayer, new ModNetwork.OpenPartiesS2CPacket(calendar.partyDirectory(serverPlayer.getUUID())));
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
