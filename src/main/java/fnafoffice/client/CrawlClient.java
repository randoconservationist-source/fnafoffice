package fnafoffice.client;

import fnafoffice.FnafOffice;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = FnafOffice.ID, value = Dist.CLIENT)
public class CrawlClient {
    private static final double SPEED = 0.07; // blocks per tick
    private static final List<Vec3> points = new ArrayList<>();
    private static Marker camera;
    private static int next, ticks;
    private static float yaw, startYaw;
    private static double left;

    public static void start(BlockPos entrance, List<BlockPos> path) {
        Minecraft mc = Minecraft.getInstance();
        if (camera != null || mc.level == null || mc.player == null) return;
        points.clear();
        points.add(Vec3.atBottomCenterOf(entrance).add(0, 0.45, 0));
        for (BlockPos pos : path) points.add(Vec3.atBottomCenterOf(pos).add(0, 0.45, 0));
        left = 0;
        for (int i = 1; i < points.size(); i++) left += points.get(i).distanceTo(points.get(i - 1));
        next = 1;
        ticks = 0;
        startYaw = mc.player.getYRot();
        yaw = heading(points.get(0), points.get(1), startYaw);
        camera = new Marker(EntityType.MARKER, mc.level);
        camera.setPos(points.get(0));
        camera.setOldPosAndRot();
        mc.setCameraEntity(camera);
    }

    private static float heading(Vec3 from, Vec3 to, float fallback) {
        double dx = to.x - from.x, dz = to.z - from.z;
        if (dx * dx + dz * dz < 0.0001) return fallback;
        return (float) Math.toDegrees(Math.atan2(-dx, dz));
    }

    private static void stop() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.setCameraEntity(mc.player);
            mc.player.setYRot(yaw);
            mc.player.setXRot(0);
        }
        camera = null;
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (camera == null) return;
        if (mc.level != camera.level() || mc.player == null || !mc.player.isAlive()) { stop(); return; }
        if (mc.isPaused()) return;
        camera.setOldPosAndRot();
        Vec3 here = camera.position();
        Vec3 target = points.get(next);
        double distance = here.distanceTo(target);
        if (distance <= SPEED) {
            camera.setPos(target);
            if (++next >= points.size()) { stop(); return; }
        } else {
            camera.setPos(here.add(target.subtract(here).scale(SPEED / distance)));
        }
        left -= Math.min(distance, SPEED);
        yaw += Mth.wrapDegrees(heading(here, target, yaw) - yaw) * 0.2f;
        if (++ticks % 9 == 0) {
            mc.level.playLocalSound(here.x, here.y, here.z, SoundEvents.COPPER_STEP, SoundSource.PLAYERS,
                    1f, 0.6f + mc.level.random.nextFloat() * 0.2f, false);
        }
    }

    @SubscribeEvent
    static void angles(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (camera == null || mc.player == null) return;
        double time = ticks + event.getPartialTick();
        float look = Mth.clamp(Mth.wrapDegrees(mc.player.getYRot() - startYaw), -35, 35);
        event.setYaw(yaw + look);
        event.setPitch(Mth.clamp(mc.player.getXRot(), -25, 25) + (float) Math.sin(time * 0.7) * 1.5f);
        event.setRoll((float) Math.sin(time * 0.35) * 4);
    }

    @SubscribeEvent
    static void hand(RenderHandEvent event) {
        if (camera != null) event.setCanceled(true);
    }

    // fade in from black, and back to black at the exit
    @SubscribeEvent
    static void fade(RenderGuiEvent.Post event) {
        if (camera == null) return;
        double in = 1 - ticks / 12.0, out = 1 - left / 0.9;
        int alpha = (int) (Mth.clamp(Math.max(in, out), 0, 1) * 255);
        if (alpha > 3) {
            event.getGuiGraphics().fill(0, 0, event.getGuiGraphics().guiWidth(),
                    event.getGuiGraphics().guiHeight(), alpha << 24);
        }
    }
}
