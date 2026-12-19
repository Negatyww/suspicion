package dev.suspicion.module.movement;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class Eagle extends Module {
    public Eagle() {
        super("Eagle", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.world == null || client.currentScreen != null) {
            return;
        }
        if (!player.isOnGround()) {
            player.setSneaking(false);
            return;
        }

        double yaw = Math.toRadians(player.getYaw());
        Vec3d look = new Vec3d(-Math.sin(yaw), 0.0, Math.cos(yaw)).normalize().multiply(0.8);
        BlockPos ahead = BlockPos.ofFloored(player.getX() + look.x, player.getY() - 0.1, player.getZ() + look.z);
        player.setSneaking(client.world.getBlockState(ahead).isAir());
    }

    @Override
    protected void onDisable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.setSneaking(false);
        }
    }
}
