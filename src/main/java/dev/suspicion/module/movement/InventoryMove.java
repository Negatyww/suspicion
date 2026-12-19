package dev.suspicion.module.movement;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.input.Input;

public class InventoryMove extends Module {
    public InventoryMove() {
        super("InventoryMove", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient client) {
        if (!(client.currentScreen instanceof HandledScreen<?>) || client.player == null) {
            return;
        }
        Input input = client.player.input;

        boolean forward = client.options.forwardKey.isPressed();
        boolean back = client.options.backKey.isPressed();
        boolean left = client.options.leftKey.isPressed();
        boolean right = client.options.rightKey.isPressed();

        input.movementForward = (forward ? 1.0f : 0.0f) - (back ? 1.0f : 0.0f);
        input.movementSideways = (left ? 1.0f : 0.0f) - (right ? 1.0f : 0.0f);
        input.jumping = client.options.jumpKey.isPressed();
        input.sneaking = client.options.sneakKey.isPressed();
    }
}
