package dev.suspicion.module.combat;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.setting.DoubleSetting;
import dev.suspicion.util.TargetUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public class TargetStrafe extends Module {
    private final DoubleSetting radius = add(new DoubleSetting("Radius", "Promien orbity", 2.0, 0.5, 4.0));

    public TargetStrafe() {
        super("TargetStrafe", Category.COMBAT);
    }

    @Override
    public void onTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.world == null || client.currentScreen != null) {
            return;
        }
        if (!player.isOnGround()) {
            return;
        }

        LivingEntity target = TargetUtil.findNearest(client, player, 6.0);
        if (target == null) {
            return;
        }

        double dx = player.getX() - target.getX();
        double dz = player.getZ() - target.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance < 0.01) {
            return;
        }

        double orbitX = -dz / distance;
        double orbitZ = dx / distance;
        double push = (distance - radius.getValue()) * 0.05;

        player.addVelocity(
                orbitX * 0.15 + dx / distance * push,
                0.0,
                orbitZ * 0.15 + dz / distance * push
        );
    }
}
