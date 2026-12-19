package dev.suspicion.module.player;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

public class AutoSoup extends Module {
    private int delay;

    public AutoSoup() {
        super("AutoSoup", Category.PLAYER);
    }

    @Override
    public void onTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.interactionManager == null || client.currentScreen != null) {
            return;
        }
        if (player.getHealth() > 15.0f || delay-- > 0) {
            return;
        }

        PlayerInventory inventory = player.getInventory();
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (stack.isOf(Items.MUSHROOM_STEW) || stack.isOf(Items.SUSPICIOUS_STEW)) {
                inventory.selectedSlot = slot;
                client.interactionManager.interactItem(player, Hand.MAIN_HAND);
                delay = 20;
                return;
            }
        }
    }
}
