package fnafoffice;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class VentBlock extends Block implements EntityBlock {
    public VentBlock(Properties properties) { super(properties); }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new VentBlockEntity(pos, state); }

    @Override
    protected RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof VentBlockEntity vent) || vent.path.isEmpty()) {
            if (!level.isClientSide) player.displayClientMessage(Component.literal("This vent has no path yet"), true);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (level.isClientSide) {
            fnafoffice.client.CrawlClient.start(pos, vent.path);
        } else if (player instanceof ServerPlayer server) {
            BlockPos end = vent.path.get(vent.path.size() - 1);
            server.connection.teleport(end.getX() + 0.5, end.getY(), end.getZ() + 0.5, server.getYRot(), 0);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
