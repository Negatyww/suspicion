package dev.suspicion.module.combat;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.util.TargetUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

public class Criticals extends Module {
    public Criticals() {
        super("Criticals", Category.COMBAT);
    }

    @Override
    public void onTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.world == null || client.currentScreen != null) {
            return;
        }
        if (!player.isOnGround() || player.isTouchingWater() || player.hasVehicle()) {
            return;
        }
        if (player.getAttackCooldownProgress(0.0f) < 1.0f) {
            return;
        }
        if (TargetUtil.findNearest(client, player, 3.0) == null) {
            return;
        }
        player.jump();
    }
}
