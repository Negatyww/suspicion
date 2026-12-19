package dev.suspicion.module.player;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.hit.BlockHitResult;

public class AutoTool extends Module {
    private boolean wasAttack;

    public AutoTool() {
        super("AutoTool", Category.PLAYER);
    }

    @Override
    public void onTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        boolean attack = client.options.attackKey.isPressed();

        if (player != null && client.world != null && client.currentScreen == null
                && attack && !wasAttack && client.crosshairTarget instanceof BlockHitResult hit) {
            BlockState state = client.world.getBlockState(hit.getBlockPos());
            PlayerInventory inventory = player.getInventory();
            int bestSlot = -1;
            float bestSpeed = 1.0f;

            for (int slot = 0; slot < 9; slot++) {
                float speed = inventory.getStack(slot).getMiningSpeedMultiplier(state);
                if (speed > bestSpeed) {
                    bestSpeed = speed;
                    bestSlot = slot;
                }
            }
            if (bestSlot != -1) {
                inventory.selectedSlot = bestSlot;
            }
        }
        wasAttack = attack;
    }
}
