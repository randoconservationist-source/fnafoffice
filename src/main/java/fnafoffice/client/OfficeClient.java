package fnafoffice.client;

import fnafoffice.FnafOffice;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.Input;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = FnafOffice.ID, value = Dist.CLIENT)
public class OfficeClient {
    private static BlockPos chair;
    private static float deskYaw, camYaw, camPitch, viewOffset;
    private static long last;

    public static void sit(BlockPos pos, float yaw) {
        chair = pos;
        deskYaw = camYaw = yaw;
        camPitch = viewOffset = 0;
        last = System.nanoTime();
    }

    @SubscribeEvent
    static void lockMovement(MovementInputUpdateEvent event) {
        if (chair == null) return;
        Input input = event.getInput();
        boolean farAway = event.getEntity().position().distanceTo(Vec3.atBottomCenterOf(chair)) > 2;
        if (input.shiftKeyDown || farAway || !event.getEntity().isAlive()) chair = null;
        input.forwardImpulse = 0;
        input.leftImpulse = 0;
        input.up = input.down = input.left = input.right = false;
        input.jumping = false;
        input.shiftKeyDown = false;
    }

    @SubscribeEvent
    static void camera(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (chair == null || mc.player == null) return;
        float partial = (float) event.getPartialTick();
        float rel = Mth.wrapDegrees(mc.player.getViewYRot(partial) - deskYaw);
        if (Math.abs(rel) <= 42) viewOffset = 0;
        else if (Math.abs(rel) >= 138) viewOffset = 180;
        else if (rel >= -132 && rel <= -48) viewOffset = -90;
        else if (rel >= 48 && rel <= 132) viewOffset = 90;

        long now = System.nanoTime();
        float blend = 1 - (float) Math.exp(-(now - last) / 1.0e9 * 10);
        last = now;
        camYaw += Mth.wrapDegrees(deskYaw + viewOffset - camYaw) * blend;
        float wantedPitch = Mth.clamp(mc.player.getViewXRot(partial) * 0.4f, -12, 15);
        camPitch += (wantedPitch - camPitch) * blend;
        event.setYaw(camYaw);
        event.setPitch(camPitch);
    }

    @SubscribeEvent
    static void hideHand(RenderHandEvent event) {
        if (chair != null) event.setCanceled(true);
    }

    // replaces the crosshair with a dot that shows where you are really aiming
    @SubscribeEvent
    static void cursor(RenderGuiLayerEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (chair == null || mc.player == null || !event.getName().equals(VanillaGuiLayers.CROSSHAIR)) return;
        event.setCanceled(true);
        GuiGraphics gui = event.getGuiGraphics();
        Vec3 aim = mc.player.getViewVector(1);
        Vec3 forward = Vec3.directionFromRotation(camPitch, camYaw);
        Vec3 right = forward.cross(new Vec3(0, 1, 0)).normalize();
        Vec3 up = right.cross(forward);
        double depth = aim.dot(forward);
        if (depth < 0.1) return;
        double scale = gui.guiHeight() / 2.0 / Math.tan(Math.toRadians(mc.options.fov().get()) / 2);
        int x = (int) (gui.guiWidth() / 2.0 + aim.dot(right) / depth * scale);
        int y = (int) (gui.guiHeight() / 2.0 - aim.dot(up) / depth * scale);
        gui.fill(x - 2, y - 2, x + 2, y + 2, 0xFFFF2020);
    }
}
