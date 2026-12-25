package fnafoffice;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class OfficeWand extends Item {
    public OfficeWand(Properties properties) { super(properties); }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        if (!level.getBlockState(pos).canBeReplaced()) return InteractionResult.FAIL;
        if (!level.isClientSide) {
            level.setBlock(pos, FnafOffice.SPOT.get().defaultBlockState()
                    .setValue(OfficeSpotBlock.FACING, context.getHorizontalDirection()), 3);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
