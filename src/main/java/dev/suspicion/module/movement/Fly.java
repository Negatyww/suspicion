package dev.suspicion.module.movement;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.setting.DoubleSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public class Fly extends Module {
    private final DoubleSetting speed = add(new DoubleSetting("Speed", "Predkosc pionowa", 0.3, 0.1, 1.0));

    public Fly() {
        super("Fly", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.currentScreen != null) {
            return;
        }

        Vec3d velocity = player.getVelocity();
        double vertical = 0.0;
        if (client.options.jumpKey.isPressed()) {
            vertical = speed.getValue();
        } else if (client.options.sneakKey.isPressed()) {
            vertical = -speed.getValue();
        }
        player.setVelocity(velocity.x, vertical, velocity.z);
    }
}
