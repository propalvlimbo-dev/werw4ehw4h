package sg.gui.cosmetics;

import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import sg.ec.WeaponSkinStacks;
import sg.gui.click.ClickGuiScreen;
import sg.gui.third.ThirdGuiPanelScreen;
import sg.render.ClientCosmeticSelections;
import sg.render.WeaponSkinVariant;

/** Orbit camera for the player's own character while the cosmetics tab is open. */
public final class CosmeticsCameraController {
    private static boolean active;
    private static boolean exiting;
    private static boolean suspendedUntilClosed;
    private static CameraType previousPerspective;
    private static int lastFocus = -1;
    private static float targetYaw, currentYaw;
    private static float targetPitch = 12.0F, currentPitch = 12.0F;
    private static float targetDistance = 3.4F, currentDistance = 3.4F;
    private static float targetOffsetY = 1.0F, currentOffsetY = 1.0F;
    private static long lastFrameNanos;
    private static long entranceStartedNanos, exitStartedNanos;
    private static Vec3 entrancePosition, exitPosition, lastPosition;
    private static float entranceYaw, entrancePitch, exitYaw, exitPitch, lastYaw, lastPitch;
    private static final float ENTRANCE_SECONDS = 1.25F;
    private static final float EXIT_SECONDS = 0.95F;

    private CosmeticsCameraController() { }

    public static boolean isActive() {
        return active && isCosmeticsOpen();
    }

    private static boolean isCosmeticsOpen() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return false;
        if (mc.gui.screen() instanceof ThirdGuiPanelScreen third) return third.isCosmeticsActive();
        return mc.gui.screen() instanceof ClickGuiScreen screen && screen.isCosmeticsCameraViewActive();
    }

    /** Start from the last rendered camera, even if a previous exit is still running. */
    public static void enter() {
        if (active || suspendedUntilClosed || !isCosmeticsOpen()) return;
        Minecraft mc = Minecraft.getInstance();
        if (!exiting) previousPerspective = mc.options.getCameraType();
        active = true;
        exiting = false;
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        lastFocus = -1;
        targetYaw = currentYaw = -mc.player.getYRot();
        targetPitch = currentPitch = 12.0F;
        targetOffsetY = currentOffsetY = 1.35F;
        targetDistance = currentDistance = 4.1F;
        entrancePosition = null; // captured at the next camera frame, BEFORE vanilla placement
        lastFrameNanos = System.nanoTime();
    }

    /** Fly back into the player; do not restore first person until the flight is over. */
    public static void exit() {
        if (!active) return;
        active = false;
        lastFocus = -1;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || lastPosition == null || previousPerspective == null) {
            finishExit();
            return;
        }
        exiting = true;
        exitStartedNanos = System.nanoTime();
        exitPosition = lastPosition;
        exitYaw = lastYaw;
        exitPitch = lastPitch;
        entrancePosition = null;
        // For an original third-person view, vanilla provides the final camera pose.
        // For first person, keep the player visible until the camera reaches their eyes.
        if (previousPerspective != CameraType.FIRST_PERSON && mc.options.getCameraType() == CameraType.THIRD_PERSON_BACK) {
            mc.options.setCameraType(previousPerspective);
        }
    }

    private static void finishExit() {
        Minecraft mc = Minecraft.getInstance();
        if (previousPerspective != null && mc.options.getCameraType() == CameraType.THIRD_PERSON_BACK) {
            mc.options.setCameraType(previousPerspective);
        }
        active = false;
        exiting = false;
        previousPerspective = null;
        entrancePosition = exitPosition = lastPosition = null;
    }

    private static float easedProgress(long started, float seconds) {
        float progress = Mth.clamp((System.nanoTime() - started) / (seconds * 1_000_000_000.0F), 0.0F, 1.0F);
        return progress * progress * progress * (progress * (progress * 6.0F - 15.0F) + 10.0F);
    }

    /** Runs after vanilla third-person placement and HMI's perspective transition. */
    public static void apply(Camera camera, float partialTick, Vec3 frameStart, float startYaw, float startPitch) {
        Minecraft mc = Minecraft.getInstance();
        if (!isCosmeticsOpen()) suspendedUntilClosed = false;
        if (active && !isCosmeticsOpen()) exit();
        if (mc.player == null) {
            if (active || exiting) finishExit();
            return;
        }
        if (exiting) {
            if (mc.options.getCameraType() != CameraType.THIRD_PERSON_BACK
                && mc.options.getCameraType() != previousPerspective) {
                suspendedUntilClosed = true;
                finishExit(); // the user changed perspective manually
                return;
            }
            float progress = Mth.clamp((System.nanoTime() - exitStartedNanos) / (EXIT_SECONDS * 1_000_000_000.0F), 0.0F, 1.0F);
            float eased = easedProgress(exitStartedNanos, EXIT_SECONDS);
            Vec3 destination = previousPerspective == CameraType.FIRST_PERSON
                ? mc.player.getEyePosition(partialTick) : camera.position();
            float destinationYaw = previousPerspective == CameraType.FIRST_PERSON ? mc.player.getYRot() : camera.yRot();
            float destinationPitch = previousPerspective == CameraType.FIRST_PERSON ? mc.player.getXRot() : camera.xRot();
            float yaw = exitYaw + Mth.wrapDegrees(destinationYaw - exitYaw) * eased;
            float pitch = Mth.lerp(eased, exitPitch, destinationPitch);
            Vec3 position = exitPosition.lerp(destination, eased);
            camera.setRotation(yaw, pitch);
            camera.setPosition(position);
            lastPosition = position;
            lastYaw = yaw;
            lastPitch = pitch;
            if (progress >= 1.0F) finishExit();
            return;
        }
        if (!isActive()) return;
        if (mc.options.getCameraType() != CameraType.THIRD_PERSON_BACK) {
            suspendedUntilClosed = true;
            finishExit(); // do not fight a manual perspective change
            return;
        }
        int focus = mc.gui.screen() instanceof ThirdGuiPanelScreen third
            ? third.getCosmeticsCameraFocus()
            : ((ClickGuiScreen) mc.gui.screen()).getCosmeticsPanel().getCameraFocus();
        if (focus != lastFocus) {
            lastFocus = focus;
            if (focus == 0) focusHead();
            else if (focus == 1) focusBack();
            else focusBody();
        }
        if (entrancePosition == null) {
            // The camera has already been repositioned by vanilla on this frame;
            // use its PREVIOUS frame pose to avoid a one-frame jump at entry.
            entrancePosition = frameStart;
            entranceYaw = startYaw;
            entrancePitch = startPitch;
            entranceStartedNanos = System.nanoTime();
        }
        tick();
        double x = Mth.lerp((double)partialTick, mc.player.xo, mc.player.getX());
        double y = Mth.lerp((double)partialTick, mc.player.yo, mc.player.getY());
        double z = Mth.lerp((double)partialTick, mc.player.zo, mc.player.getZ());
        double yaw = Math.toRadians(currentYaw);
        double pitch = Math.toRadians(currentPitch);
        double radius = currentDistance * Math.cos(pitch);
        // Keep the character in the clear space between the category rail and browser.
        double lateral = mc.gui.screen() instanceof ThirdGuiPanelScreen ? 0.65 : 0.0;
        Vec3 destination = new Vec3(
            x + radius * Math.sin(yaw) + lateral * Math.cos(yaw),
            y + currentOffsetY + currentDistance * Math.sin(pitch),
            z + radius * Math.cos(yaw) - lateral * Math.sin(yaw)
        );
        float eased = easedProgress(entranceStartedNanos, ENTRANCE_SECONDS);
        float destinationYaw = 180.0F - currentYaw;
        float renderedYaw = entranceYaw + Mth.wrapDegrees(destinationYaw - entranceYaw) * eased;
        float renderedPitch = Mth.lerp(eased, entrancePitch, currentPitch);
        Vec3 renderedPosition = entrancePosition.lerp(destination, eased);
        camera.setRotation(renderedYaw, renderedPitch);
        camera.setPosition(renderedPosition);
        lastPosition = renderedPosition;
        lastYaw = renderedYaw;
        lastPitch = renderedPitch;
    }

    /** A render-state-only weapon: never changes the inventory or the server's held item. */
    public static ItemStack previewHeldItem(LivingEntity entity, ItemStack original) {
        Minecraft mc = Minecraft.getInstance();
        if (entity != mc.player) return original;
        if (!isActive()) return WeaponSkinStacks.applySelectedSkin(original);
        boolean mace;
        if (mc.gui.screen() instanceof ThirdGuiPanelScreen third) {
            if (!third.isSkinChangerTab()) return WeaponSkinStacks.applySelectedSkin(original);
            mace = third.isMacePreview();
        } else if (mc.gui.screen() instanceof ClickGuiScreen first) {
            if (!first.getCosmeticsPanel().isSkinChangerTab()) return WeaponSkinStacks.applySelectedSkin(original);
            mace = first.getCosmeticsPanel().isMacePreview();
        } else {
            return WeaponSkinStacks.applySelectedSkin(original);
        }
        WeaponSkinVariant variant = mace ? ClientCosmeticSelections.getSelectedMaceSkin() : ClientCosmeticSelections.getSelectedSwordSkin();
        ItemStack preview = new ItemStack(mace ? Items.MACE : Items.DIAMOND_SWORD);
        if (variant != null) preview.set(DataComponents.ITEM_MODEL, variant.getItemModelId());
        return preview;
    }

    public static void focusHead() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) targetYaw = nearestYaw(-mc.player.getYRot());
        targetPitch = 6.0F;
        targetDistance = 2.7F;
        targetOffsetY = 1.58F;
    }

    public static void focusBack() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) targetYaw = nearestYaw(180.0F - mc.player.getYRot() + 25.0F);
        targetPitch = 14.0F;
        targetDistance = 4.2F;
        targetOffsetY = 1.25F;
    }

    public static void focusBody() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) targetYaw = nearestYaw(-mc.player.getYRot());
        targetPitch = 12.0F;
        targetDistance = 4.1F;
        targetOffsetY = 1.0F;
    }

    private static float nearestYaw(float desired) {
        return currentYaw + Mth.wrapDegrees(desired - currentYaw);
    }

    public static void onMouseDrag(double dx, double dy) {
        if (!isActive()) return;
        targetYaw += (float) dx * 0.45F;
        targetPitch = Mth.clamp(targetPitch + (float) dy * 0.35F, -30.0F, 65.0F);
    }

    public static void onMouseScroll(double amount) {
        if (!isActive()) return;
        targetDistance = Mth.clamp(targetDistance - (float) amount * 0.25F, 2.2F, 6.5F);
    }

    private static void tick() {
        long now = System.nanoTime();
        float seconds = Mth.clamp((now - lastFrameNanos) / 1_000_000_000.0F, 0.0F, 0.1F);
        lastFrameNanos = now;
        float factor = 1.0F - (float) Math.exp(-5.0F * seconds);
        currentYaw += Mth.wrapDegrees(targetYaw - currentYaw) * factor;
        currentPitch = Mth.lerp(factor, currentPitch, targetPitch);
        currentDistance = Mth.lerp(factor, currentDistance, targetDistance);
        currentOffsetY = Mth.lerp(factor, currentOffsetY, targetOffsetY);
    }

    public static float getYaw() { return currentYaw; }
    public static float getPitch() { return currentPitch; }
    public static float getDistance() { return currentDistance; }
    public static float getOffsetY() { return currentOffsetY; }
}
