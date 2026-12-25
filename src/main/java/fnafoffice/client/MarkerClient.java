package fnafoffice.client;

import fnafoffice.FnafOffice;
import fnafoffice.VentBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

// shows the invisible spots and vent paths, only while you hold the wand
@EventBusSubscriber(modid = FnafOffice.ID, value = Dist.CLIENT)
public class MarkerClient {
    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.level.getGameTime() % 10 != 0) return;
        if (!mc.player.getMainHandItem().is(FnafOffice.WAND.get())) return;
        BlockPos me = mc.player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(me.offset(-12, -3, -12), me.offset(12, 3, 12))) {
            if (mc.level.getBlockState(pos).is(FnafOffice.SPOT.get())) {
                dot(mc, pos, true);
            } else if (mc.level.getBlockEntity(pos) instanceof VentBlockEntity vent) {
                dot(mc, pos, true);
                for (BlockPos point : vent.path) dot(mc, point, false);
            }
        }
    }

    private static void dot(Minecraft mc, BlockPos pos, boolean start) {
        mc.level.addParticle(start ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.END_ROD,
                pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, 0, 0, 0);
    }
}
