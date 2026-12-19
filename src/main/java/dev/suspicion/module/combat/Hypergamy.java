package dev.suspicion.module.combat;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.setting.BooleanSetting;
import dev.suspicion.setting.DoubleSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public class Hypergamy extends Module {
    private final BooleanSetting positive = add(new BooleanSetting("Positive", "Idzie do celu (off = ucieka)", true));
    private final BooleanSetting targetPlayers = add(new BooleanSetting("Players", "Celuje w graczy", true));
    private final BooleanSetting targetMobs = add(new BooleanSetting("Mobs", "Celuje w moby", false));
    private final DoubleSetting range = add(new DoubleSetting("Range", "Zasieg szukania", 32.0, 8.0, 128.0));
    private final DoubleSetting speed = add(new DoubleSetting("Speed", "Predkosc", 0.2, 0.05, 0.5));

    public Hypergamy() {
        super("Hypergamy", Category.COMBAT);
    }

    @Override
    public void onTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.world == null || client.currentScreen != null || !player.isOnGround()) {
            return;
        }

        LivingEntity target = findTarget(client, player);
        if (target == null) {
            return;
        }

        double dx = target.getX() - player.getX();
        double dz = target.getZ() - player.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance < 0.001) {
            return;
        }
        if (positive.isEnabled() && distance < 1.5) {
            return;
        }

        double direction = positive.isEnabled() ? 1.0 : -1.0;
        player.addVelocity(
                dx / distance * speed.getValue() * direction,
                0.0,
                dz / distance * speed.getValue() * direction
        );
    }

    private LivingEntity findTarget(MinecraftClient client, PlayerEntity player) {
        LivingEntity best = null;
        double bestDistance = range.getValue() * range.getValue();

        for (Entity entity : client.world.getEntities()) {
            if (!(entity instanceof LivingEntity living) || living == player || !living.isAlive()) {
                continue;
            }
            if (living instanceof PlayerEntity) {
                if (!targetPlayers.isEnabled()) {
                    continue;
                }
            } else if (!targetMobs.isEnabled()) {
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
