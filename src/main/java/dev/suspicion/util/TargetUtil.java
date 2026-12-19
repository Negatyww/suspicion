package dev.suspicion.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;

public final class TargetUtil {
    private TargetUtil() {
    }

    public static LivingEntity findNearest(MinecraftClient client, PlayerEntity player, double range) {
        if (client.world == null) {
            return null;
        }
        Box searchBox = player.getBoundingBox().expand(range);
        LivingEntity best = null;
        double bestDistance = range * range;

        for (Entity entity : client.world.getOtherEntities(player, searchBox)) {
            if (!(entity instanceof LivingEntity living) || living == player || !living.isAlive()) {
                continue;
            }
            double distance = player.squaredDistanceTo(living);
            if (distance <= bestDistance) {
                bestDistance = distance;
                best = living;
            }
        }
        return best;
    }
}
