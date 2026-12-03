package sg.gui.cosmetics;

import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import sg.render.ClientCosmeticSelections;
import sg.render.WeaponSkinVariant;
import sg.ec.WeaponSkinStacks;
import net.minecraft.world.phys.Vec3;
import sg.gui.click.ClickGuiScreen;
import sg.gui.third.ThirdGuiPanelScreen;
import sg.modules.ModuleCategory;

/** Orbit camera for the player's own character while the cosmetics tab is open. */
public final class CosmeticsCameraController {
    private static boolean active;
    private static CameraType previousPerspective;
    private static int lastFocus = -1;
    private static float targetYaw, currentYaw;
    private static float targetPitch = 12.0F, currentPitch = 12.0F;
    private static float targetDistance = 3.4F, currentDistance = 3.4F;
    private static float targetOffsetY = 1.0F, currentOffsetY = 1.0F;
    private static long lastFrameNanos;
    private static long entranceStartedNanos;
    private static Vec3 entrancePosition;
    private static float entranceYaw, entrancePitch;
    private static final float ENTRANCE_SECONDS = 1.1F;

    private CosmeticsCameraController() { }

    public static boolean isActive() {
        return active && isCosmeticsOpen();
    }

    private static boolean isCosmeticsOpen() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return false;
        if (mc.gui.screen() instanceof ThirdGuiPanelScreen third) return third.isCosmeticsActive();
        return mc.gui.screen() instanceof ClickGuiScreen screen
            && screen.getCurrentCategory() == ModuleCategory.COSMETICS;
    }

    /** Called on tab selection; remembers the user's original camera perspective. */
    public static void enter() {
        if (active || !isCosmeticsOpen()) return;
        Minecraft mc = Minecraft.getInstance();
        active = true;
        previousPerspective = mc.options.getCameraType();
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        lastFocus = -1;
        targetYaw = -mc.player.getYRot(); // directly in front of the player
        currentYaw = targetYaw;
        targetPitch = currentPitch = 12.0F;
        targetOffsetY = currentOffsetY = 1.35F;
        targetDistance = currentDistance = 4.1F;
        entrancePosition = null; // capture the actual camera on the first rendered frame
        lastFrameNanos = System.nanoTime();
    }

    /** Restore the user's perspective, including when the screen is replaced. */
    public static void exit() {
        if (!active) return;
        active = false;
        lastFocus = -1;
        entrancePosition = null;
        Minecraft mc = Minecraft.getInstance();
        if (previousPerspective != null && mc.options.getCameraType() == CameraType.THIRD_PERSON_BACK) {
            mc.options.setCameraType(previousPerspective);
        }
        previousPerspective = null;
    }

    /** Apply after vanilla third-person placement and perspective transitions. */
    public static void apply(Camera camera, float partialTick) {
        if (active && !isCosmeticsOpen()) exit();
        if (!isActive()) return;
        Minecraft mc = Minecraft.getInstance();
        int focus = mc.gui.screen() instanceof ThirdGuiPanelScreen third
            ? third.getCosmeticsCameraFocus()
            : ((ClickGuiScreen) mc.gui.screen()).getCosmeticsPanel().getCameraFocus();
        if (focus != lastFocus) {
            lastFocus = focus;
            if (focus == 0) focusHead();
            else if (focus == 1) focusBack();
            else focusBody();
        }
        // Start from the actual pre-override camera (including any perspective animation),
        // rather than teleporting it to a point close to the character.
        if (entrancePosition == null) {
            entrancePosition = camera.position();
            entranceYaw = camera.yRot();
            entrancePitch = camera.xRot();
            entranceStartedNanos = System.nanoTime();
        }
        tick();

        // Interpolate the player's feet to avoid judder while walking.
        double x = Mth.lerp((double)partialTick, mc.player.xo, mc.player.getX());
        double y = Mth.lerp((double)partialTick, mc.player.yo, mc.player.getY());
        double z = Mth.lerp((double)partialTick, mc.player.zo, mc.player.getZ());
        double yaw = Math.toRadians(currentYaw);
        double pitch = Math.toRadians(currentPitch);
        double radius = currentDistance * Math.cos(pitch);
        // In Third GUI the character stands between the left category rail and
        // right item browser, not underneath the browser at screen centre.
        double lateral = mc.gui.screen() instanceof ThirdGuiPanelScreen ? 0.65 : 0.0;
        Vec3 destination = new Vec3(
            x + radius * Math.sin(yaw) + lateral * Math.cos(yaw),
            y + currentOffsetY + currentDistance * Math.sin(pitch),
            z + radius * Math.cos(yaw) - lateral * Math.sin(yaw)
        );
        float progress = Mth.clamp((System.nanoTime() - entranceStartedNanos) / (ENTRANCE_SECONDS * 1_000_000_000.0F), 0.0F, 1.0F);
        // Quintic smoothstep: zero velocity at both ends of the camera move.
        float eased = progress * progress * progress * (progress * (progress * 6.0F - 15.0F) + 10.0F);
        float destinationYaw = 180.0F - currentYaw;
        camera.setRotation(entranceYaw + Mth.wrapDegrees(destinationYaw - entranceYaw) * eased,
            Mth.lerp(eased, entrancePitch, currentPitch));
        camera.setPosition(entrancePosition.lerp(destination, eased));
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
        // The camera stays still once it has reached the focus. Only dragging can
        // change its angle; switching cosmetics changes it deliberately.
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
