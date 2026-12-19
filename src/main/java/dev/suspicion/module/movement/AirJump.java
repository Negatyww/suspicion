package dev.suspicion.module.movement;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public class AirJump extends Module {
    private boolean wasJump;
    private int airJumps;

    public AirJump() {
        super("AirJump", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.currentScreen != null) {
            return;
        }

        boolean jump = client.options.jumpKey.isPressed();
        if (player.isOnGround()) {
            airJumps = 0;
        } else if (jump && !wasJump && airJumps < 3) {
            Vec3d velocity = player.getVelocity();
            player.setVelocity(velocity.x, 0.42, velocity.z);
            airJumps++;
        }
        wasJump = jump;
    }
}
