package dev.suspicion.module.movement;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public class Spider extends Module {
    public Spider() {
        super("Spider", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.currentScreen != null || !player.horizontalCollision) {
            return;
        }
        boolean moving = client.options.forwardKey.isPressed() || client.options.backKey.isPressed()
                || client.options.leftKey.isPressed() || client.options.rightKey.isPressed();
        if (moving) {
            Vec3d velocity = player.getVelocity();
            player.setVelocity(velocity.x, 0.2, velocity.z);
        }
    }
}
