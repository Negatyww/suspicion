package dev.suspicion.module.combat;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.util.TargetUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.command.argument.EntityAnchorArgumentType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;

public class HitSelect extends Module {
    private int delay;

    public HitSelect() {
        super("HitSelect", Category.COMBAT);
    }

    @Override
    public void onTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.interactionManager == null || client.currentScreen != null) {
            return;
        }
        if (player.getAttackCooldownProgress(0.0f) < 1.0f) {
            return;
        }

        LivingEntity target = TargetUtil.findNearest(client, player, 3.0);
        if (target == null || target.hurtTime > 0) {
            return;
        }
        if (delay-- > 0) {
            return;
        }

        player.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES, target.getEyePos());
        client.interactionManager.attackEntity(player, target);
        player.swingHand(Hand.MAIN_HAND);
        delay = 8;
    }
}
