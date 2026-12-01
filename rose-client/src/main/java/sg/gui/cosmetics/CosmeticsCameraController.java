package sg.gui.cosmetics;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

/**
 * Контроллер GTA-камеры для меню косметики:
 * плавно направляет камеру на нужную часть тела персонажа при выборе категории
 * и позволяет свободно вращать обзор мышкой.
 */
public final class CosmeticsCameraController {
    private static boolean active = false;
    private static float targetYaw = 180.0F;
    private static float targetPitch = 10.0F;
    private static float targetDistance = 3.2F;
    private static float targetOffsetY = 1.1F;

    private static float currentYaw = 180.0F;
    private static float currentPitch = 10.0F;
    private static float currentDistance = 3.2F;
    private static float currentOffsetY = 1.1F;

    private CosmeticsCameraController() {}

    public static void enter() {
        active = true;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            targetYaw = mc.player.getYaw() + 180.0F;
            currentYaw = targetYaw;
        }
        focusBody();
    }

    public static void exit() {
        active = false;
    }

    public static boolean isActive() {
        return active;
    }

    /** Наезд камеры на голову (шляпы, уши, маски, очки). */
    public static void focusHead() {
        targetPitch = 5.0F;
        targetDistance = 1.8F;
        targetOffsetY = 1.62F;
    }

    /** Вид со спины/сбоку (крылья, рюкзаки, хвосты). */
    public static void focusBack() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            targetYaw = mc.player.getYaw() + 25.0F;
        }
        targetPitch = 12.0F;
        targetDistance = 2.8F;
        targetOffsetY = 1.2F;
    }

    /** Общий орбитальный вид (питомцы, всё тело). */
    public static void focusBody() {
        targetPitch = 12.0F;
        targetDistance = 3.4F;
        targetOffsetY = 1.0F;
    }

    /** Вращение камеры мышкой (drag). */
    public static void onMouseDrag(double deltaX, double deltaY) {
        if (!active) return;
        targetYaw += (float) deltaX * 0.45F;
        targetPitch = MathHelper.clamp(targetPitch + (float) deltaY * 0.35F, -35.0F, 65.0F);
    }

    /** Зум колёсиком мыши. */
    public static void onMouseScroll(double amount) {
        if (!active) return;
        targetDistance = MathHelper.clamp(targetDistance - (float) amount * 0.25F, 1.3F, 5.5F);
    }

    /** Плавная интерполяция каждый кадр (вызывать в рендере камеры). */
    public static void tick(float delta) {
        if (!active) return;
        float speed = MathHelper.clamp(delta * 0.18F, 0.01F, 1.0F);
        currentYaw = MathHelper.lerpAngleDegrees(speed, currentYaw, targetYaw);
        currentPitch = MathHelper.lerp(speed, currentPitch, targetPitch);
        currentDistance = MathHelper.lerp(speed, currentDistance, targetDistance);
        currentOffsetY = MathHelper.lerp(speed, currentOffsetY, targetOffsetY);
    }

    public static float getYaw() { return currentYaw; }
    public static float getPitch() { return currentPitch; }
    public static float getDistance() { return currentDistance; }
    public static float getOffsetY() { return currentOffsetY; }
}
