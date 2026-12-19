package dev.suspicion.module.combat;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.setting.DoubleSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;

public class AutoClicker extends Module {
    private final DoubleSetting cps = add(new DoubleSetting("CPS", "Kliki na sekunde", 10.0, 1.0, 20.0));
    private int delay;

    public AutoClicker() {
        super("AutoClicker", Category.COMBAT);
    }

    @Override
    public void onTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.interactionManager == null) {
            return;
        }
        if (client.currentScreen != null || !client.options.attackKey.isPressed()) {
            return;
        }
        if (!(client.crosshairTarget instanceof EntityHitResult hit)) {
            return;
        }
        if (!(hit.getEntity() instanceof LivingEntity target) || !target.isAlive()) {
            return;
        }
        if (delay-- > 0) {
            return;
        }

        client.interactionManager.attackEntity(player, target);
        player.swingHand(Hand.MAIN_HAND);
        delay = (int) Math.round(20.0 / cps.getValue());
    }
}
