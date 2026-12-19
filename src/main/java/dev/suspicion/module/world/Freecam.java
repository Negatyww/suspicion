package dev.suspicion.module.world;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.module.ModuleManager;
import dev.suspicion.setting.DoubleSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class Freecam extends Module {
    public static Vec3d pos = Vec3d.ZERO;
    public static float yaw;
    public static float pitch;
    private static float lastYaw;
    private static float lastPitch;

    private final DoubleSetting speed = add(new DoubleSetting("Speed", "Predkosc kamery", 0.5, 0.1, 2.0));

    public Freecam() {
        super("Freecam", Category.WORLD);
    }

    public static boolean active() {
        Freecam module = ModuleManager.INSTANCE.get(Freecam.class);
        return module != null && module.isEnabled();
    }

    @Override
    protected void onEnable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.gameRenderer == null) {
            return;
        }
        Camera camera = client.gameRenderer.getCamera();
        pos = camera.getPos();
        yaw = camera.getYaw();
        pitch = camera.getPitch();
        lastYaw = client.player.getYaw();
        lastPitch = client.player.getPitch();
    }

    @Override
    public void onTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null) {
            return;
        }

        yaw += MathHelper.wrapDegrees(player.getYaw() - lastYaw);
        pitch = MathHelper.clamp(pitch + (player.getPitch() - lastPitch), -90.0f, 90.0f);
        lastYaw = player.getYaw();
        lastPitch = player.getPitch();

        Vec3d forward = Vec3d.fromPolar(pitch, yaw);
        Vec3d right = Vec3d.fromPolar(0.0f, yaw + 90.0f);
        Vec3d delta = Vec3d.ZERO;
        if (client.options.forwardKey.isPressed()) {
            delta = delta.add(forward);
        }
        if (client.options.backKey.isPressed()) {
            delta = delta.subtract(forward);
        }
        if (client.options.rightKey.isPressed()) {
            delta = delta.add(right);
        }
        if (client.options.leftKey.isPressed()) {
            delta = delta.subtract(right);
        }
        if (client.options.jumpKey.isPressed()) {
            delta = delta.add(0.0, 1.0, 0.0);
        }
        if (client.options.sneakKey.isPressed()) {
            delta = delta.add(0.0, -1.0, 0.0);
        }
        if (delta.lengthSquared() > 0.0) {
            pos = pos.add(delta.normalize().multiply(speed.getValue()));
        }

        player.input.movementForward = 0.0f;
        player.input.movementSideways = 0.0f;
        player.input.jumping = false;
    }
}
