package dev.suspicion.module.movement;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public class Jesus extends Module {
    public Jesus() {
        super("Jesus", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.currentScreen != null) {
            return;
        }
        if (!player.isTouchingWater() || client.options.jumpKey.isPressed()) {
            return;
        }
        Vec3d velocity = player.getVelocity();
        if (velocity.y < 0.08) {
            player.setVelocity(velocity.x, 0.08, velocity.z);
        }
    }
}
