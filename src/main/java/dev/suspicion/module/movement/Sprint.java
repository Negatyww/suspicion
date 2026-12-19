package dev.suspicion.module.movement;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

public class Sprint extends Module {
    public Sprint() {
        super("Sprint", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.currentScreen != null) {
            return;
        }
        if (client.options.forwardKey.isPressed() && !client.options.sneakKey.isPressed()) {
            player.setSprinting(true);
        }
    }
}
