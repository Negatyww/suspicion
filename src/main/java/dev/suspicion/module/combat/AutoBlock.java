package dev.suspicion.module.combat;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.util.TargetUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ShieldItem;
import net.minecraft.util.Hand;

public class AutoBlock extends Module {
    public AutoBlock() {
        super("AutoBlock", Category.COMBAT);
    }

    @Override
    public void onTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.world == null || client.interactionManager == null
                || client.currentScreen != null) {
            return;
        }

        if (TargetUtil.findNearest(client, player, 4.0) == null) {
            if (player.isBlocking()) {
                player.stopUsingItem();
            }
            return;
        }
        if (player.isBlocking()) {
            return;
        }

        if (player.getOffHandStack().getItem() instanceof ShieldItem) {
            client.interactionManager.interactItem(player, Hand.OFF_HAND);
        } else if (player.getMainHandStack().getItem() instanceof ShieldItem) {
            client.interactionManager.interactItem(player, Hand.MAIN_HAND);
        }
    }
}
