package dev.suspicion.module.movement;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class SafeWalk extends Module {
    public SafeWalk() {
        super("SafeWalk", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.world == null || !player.isOnGround()) {
            return;
        }

        Vec3d velocity = player.getVelocity();
        if (velocity.x == 0.0 && velocity.z == 0.0) {
            return;
        }

        Vec3d next = player.getPos().add(velocity.x, 0.0, velocity.z);
        BlockPos below = BlockPos.ofFloored(next.x, player.getY() - 0.1, next.z);
        if (client.world.getBlockState(below).isAir()) {
            player.setVelocity(0.0, velocity.y, 0.0);
        }
    }
}
