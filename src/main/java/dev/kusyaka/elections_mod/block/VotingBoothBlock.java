package dev.kusyaka.elections_mod.block;

import dev.kusyaka.elections_mod.world.WorldCalendar;
import dev.kusyaka.elections_mod.network.ModNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.chat.Component;

public class VotingBoothBlock extends Block {
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1, 0, 1, 3, 15, 15),
            Block.box(13, 0, 1, 15, 15, 15),
            Block.box(3, 13, 1, 13, 15, 15),
            Block.box(3, 2, 1, 13, 12, 3),
            Block.box(4, 0, 10, 12, 3, 15));

    public VotingBoothBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                 net.minecraft.world.phys.BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (player instanceof ServerPlayer serverPlayer) {
            WorldCalendar calendar = WorldCalendar.get(level);
            if (calendar.electionActive()) {
                ModNetwork.sendToPlayer(serverPlayer, new ModNetwork.OpenElectionS2CPacket());
            } else if (calendar.votingBoothLocked()) {
                serverPlayer.sendSystemMessage(Component.translatable(
                        "message.elections_mod.voting_locked", Component.literal(calendar.nextElectionDate())));
            } else if (!calendar.beginElection(serverPlayer) && !calendar.secondRound()) {
                serverPlayer.sendSystemMessage(Component.translatable("message.elections_mod.not_election_time"));
            }
        }
        return InteractionResult.CONSUME;
    }
}
