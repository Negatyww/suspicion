package dev.suspicion.module.player;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.setting.DoubleSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

public class AutoPot extends Module {
    private final DoubleSetting health = add(new DoubleSetting("Health", "Prog HP", 10.0, 1.0, 20.0));
    private int delay;

    public AutoPot() {
        super("AutoPot", Category.PLAYER);
    }

    @Override
    public void onTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.interactionManager == null || client.currentScreen != null) {
            return;
        }
        if (player.getHealth() > health.getValue()) {
            return;
        }
        if (delay-- > 0) {
            return;
        }

        PlayerInventory inventory = player.getInventory();
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (stack.isOf(Items.SPLASH_POTION) || stack.isOf(Items.POTION)) {
                inventory.selectedSlot = slot;
                client.interactionManager.interactItem(player, Hand.MAIN_HAND);
                delay = 20;
                return;
            }
        }
    }
}
