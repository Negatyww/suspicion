package dev.suspicion.module.player;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

public class AutoTotem extends Module {
    private int delay;

    public AutoTotem() {
        super("AutoTotem", Category.PLAYER);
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
        if (player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            return;
        }

        PlayerScreenHandler handler = player.playerScreenHandler;
        for (int slot = 9; slot <= 44; slot++) {
            if (handler.getSlot(slot).getStack().isOf(Items.TOTEM_OF_UNDYING)) {
                client.interactionManager.clickSlot(handler.syncId, slot, 40, SlotActionType.SWAP, player);
                delay = 5;
                return;
            }
        }
    }
}
