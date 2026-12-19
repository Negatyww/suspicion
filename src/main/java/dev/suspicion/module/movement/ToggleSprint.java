package dev.suspicion.module.movement;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

public class ToggleSprint extends Module {
    public ToggleSprint() {
        super("ToggleSprint", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.currentScreen != null) {
            return;
        }
        player.setSprinting(!client.options.sneakKey.isPressed());
    }
}
