package lizardcore.client.tweaks;

import lizardcore.FeatureConfig;
import lizardcore.Features;
import lizardcore.LizardCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = LizardCore.MOD_ID, value = Dist.CLIENT)
public final class SpyglassZoom {
    private static final double VANILLA_ZOOM = 10.0;
    private static final double MIN_ZOOM = 1.25;

    private static double zoom = VANILLA_ZOOM;
    private static float vanillaFov = 1.0F, oldVanillaFov = 1.0F;
    private static float zoomedFov = 1.0F, oldZoomedFov = 1.0F;

    private SpyglassZoom() {}

    private static boolean scoping() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player != null && minecraft.getCameraEntity() == minecraft.player
                && minecraft.options.getCameraType().isFirstPerson() && minecraft.player.isScoping() && Features.on("spyglass");
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.isPaused()) return;
        boolean scoping = scoping();
        if (!scoping) zoom = VANILLA_ZOOM;
        float target = minecraft.getCameraEntity() instanceof AbstractClientPlayer player ? player.getFieldOfViewModifier() : 1.0F;
        oldVanillaFov = vanillaFov;
        oldZoomedFov = zoomedFov;
        vanillaFov = Mth.clamp(Mth.lerp(0.5F, vanillaFov, target), 0.1F, 1.5F);
        zoomedFov = Math.min(Mth.lerp(0.5F, zoomedFov, scoping ? (float) (1.0 / zoom) : target), 1.5F);
    }

    @SubscribeEvent
    public static void onFov(ViewportEvent.ComputeFov event) {
        if (!event.usedConfiguredFov() || !Features.on("spyglass")) return;
        float partialTick = (float) event.getPartialTick();
        event.setFOV(event.getFOV() * Mth.lerp(partialTick, oldZoomedFov, zoomedFov) / Mth.lerp(partialTick, oldVanillaFov, vanillaFov));
    }

    @SubscribeEvent
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        if (!scoping()) return;
        double step = 1.0 + FeatureConfig.SPYGLASS_SCROLL_STEP.get();
        zoom = Mth.clamp(zoom * Math.pow(step, event.getScrollDeltaY()), MIN_ZOOM, FeatureConfig.SPYGLASS_MAX_ZOOM.get());
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onTurn(CalculatePlayerTurnEvent event) {
        if (!scoping()) return;
        if (FeatureConfig.SPYGLASS_SMOOTH_CAMERA.get()) event.setCinematicCameraEnabled(true);
        double speed = VANILLA_ZOOM / zoom;
        if (event.getCinematicCameraEnabled()) speed /= 8.0;
        event.setMouseSensitivity(((event.getMouseSensitivity() * 0.6 + 0.2) * Math.cbrt(speed) - 0.2) / 0.6);
    }

    @SubscribeEvent
    public static void onLayer(RenderGuiLayerEvent.Pre event) {
        if (event.getName().equals(VanillaGuiLayers.CROSSHAIR) && scoping() && FeatureConfig.SPYGLASS_HIDE_CROSSHAIR.get()) event.setCanceled(true);
    }
}
