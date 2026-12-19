package dev.suspicion.module.combat;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.setting.DoubleSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;

public class TriggerBot extends Module {
    private final DoubleSetting delay = add(new DoubleSetting("Delay", "Opoznienie (ticki)", 2.0, 0.0, 10.0));
    private int cooldown;

    public TriggerBot() {
        super("TriggerBot", Category.COMBAT);
    }

    @Override
    public void onTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.interactionManager == null || client.currentScreen != null) {
            return;
        }
        if (!(client.crosshairTarget instanceof EntityHitResult hit)) {
            cooldown = 0;
            return;
        }
        if (!(hit.getEntity() instanceof LivingEntity target) || !target.isAlive()) {
            return;
        }
        if (player.getAttackCooldownProgress(0.0f) < 1.0f) {
            return;
        }
        if (cooldown-- > 0) {
            return;
        }

        client.interactionManager.attackEntity(player, target);
        player.swingHand(Hand.MAIN_HAND);
        cooldown = (int) Math.round(delay.getValue());
    }
}
