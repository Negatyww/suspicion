package dev.suspicion.module.player;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

public class AutoArmor extends Module {
    private static final int[] ARMOR_SLOTS = {5, 6, 7, 8};
    private int delay;

    public AutoArmor() {
        super("AutoArmor", Category.PLAYER);
    }

    @Override
    public void onTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.interactionManager == null || client.currentScreen != null) {
            return;
        }
        if (delay-- > 0) {
            return;
        }

        PlayerScreenHandler handler = player.playerScreenHandler;
        for (int armorSlot : ARMOR_SLOTS) {
            if (!handler.getSlot(armorSlot).getStack().isEmpty()) {
                continue;
            }
            for (int slot = 9; slot <= 44; slot++) {
                ItemStack stack = handler.getSlot(slot).getStack();
                if (!(stack.getItem() instanceof ArmorItem armor)) {
                    continue;
                }
                if (8 - armor.getSlotType().getEntitySlotId() != armorSlot) {
                    continue;
                }
                client.interactionManager.clickSlot(handler.syncId, slot, 0, SlotActionType.QUICK_MOVE, player);
                delay = 5;
                return;
            }
        }
    }
}
