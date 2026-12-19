package dev.suspicion.module.combat;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.setting.BooleanSetting;
import dev.suspicion.setting.DoubleSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.command.argument.EntityAnchorArgumentType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;

public class KillAura extends Module {
    private final DoubleSetting range = add(new DoubleSetting("Range", "Zasieg ataku", 3.0, 2.5, 6.0));
    private final BooleanSetting playersOnly = add(new BooleanSetting("Players only", "Atakuje tylko graczy", false));

    public KillAura() {
        super("KillAura", Category.COMBAT);
    }

    @Override
    public void onTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.world == null || client.interactionManager == null) {
            return;
        }
        if (client.currentScreen != null) {
            return;
        }
        if (player.getAttackCooldownProgress(0.0f) < 1.0f) {
            return;
        }

        LivingEntity target = findTarget(client, player);
        if (target == null) {
            return;
        }

        player.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES, target.getEyePos());
        client.interactionManager.attackEntity(player, target);
        player.swingHand(Hand.MAIN_HAND);
    }

    private LivingEntity findTarget(MinecraftClient client, PlayerEntity player) {
        double maxRange = range.getValue();
        Box searchBox = player.getBoundingBox().expand(maxRange);
        LivingEntity best = null;
        double bestDistance = maxRange * maxRange;

        for (Entity entity : client.world.getOtherEntities(player, searchBox)) {
            if (!(entity instanceof LivingEntity living) || living == player || !living.isAlive()) {
                continue;
            }
            if (playersOnly.isEnabled() && !(living instanceof PlayerEntity)) {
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
