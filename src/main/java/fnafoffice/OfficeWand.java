package fnafoffice;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class OfficeWand extends Item {
    private static final Set<UUID> VENT_MODE = new HashSet<>();
    private static final Map<UUID, BlockPos> EDITING = new HashMap<>();

    public OfficeWand(Properties properties) { super(properties); }

    private static void tell(Player player, String text) {
        player.displayClientMessage(Component.literal(text), true);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) return InteractionResultHolder.pass(stack);
        if (!level.isClientSide) {
            UUID id = player.getUUID();
            if (EDITING.remove(id) != null) tell(player, "Vent path finished");
            else if (VENT_MODE.remove(id)) tell(player, "Wand mode: CHAIR");
            else { VENT_MODE.add(id); tell(player, "Wand mode: VENT"); }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || player.isShiftKeyDown()) return InteractionResult.PASS;
        Level level = context.getLevel();
        if (level.isClientSide) return InteractionResult.SUCCESS;
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        UUID id = player.getUUID();
        BlockPos editing = EDITING.get(id);
        if (VENT_MODE.contains(id) && editing != null
                && level.getBlockEntity(editing) instanceof VentBlockEntity vent) {
            vent.add(pos);
            tell(player, "Path point " + vent.path.size() + " (sneak + right-click to finish)");
        } else if (!level.getBlockState(pos).canBeReplaced()) {
            return InteractionResult.FAIL;
        } else if (VENT_MODE.contains(id)) {
            level.setBlock(pos, FnafOffice.VENT.get().defaultBlockState(), 3);
            EDITING.put(id, pos);
            tell(player, "Vent entrance placed. Now click along the floor of the route");
        } else {
            level.setBlock(pos, FnafOffice.SPOT.get().defaultBlockState()
                    .setValue(OfficeSpotBlock.FACING, context.getHorizontalDirection()), 3);
            tell(player, "Chair placed");
        }
        return InteractionResult.SUCCESS;
    }
}
