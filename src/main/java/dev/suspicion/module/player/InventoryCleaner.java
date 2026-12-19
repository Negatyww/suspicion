package dev.suspicion.module.player;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.setting.StringSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.SlotActionType;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class InventoryCleaner extends Module {
    private final StringSetting junk = add(new StringSetting(
            "Junk", "Fragmenty nazw itemow do wyrzucenia (po przecinku)",
            "rotten_flesh,poisonous_potato,pufferfish,spider_eye"));
    private int delay;

    public InventoryCleaner() {
        super("InventoryCleaner", Category.PLAYER);
    }

    @Override
    public void onTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.currentScreen != null || client.interactionManager == null) {
            return;
        }
        if (delay-- > 0) {
            return;
        }

        List<String> filters = filters();
        if (filters.isEmpty()) {
            return;
        }

        PlayerInventory inventory = player.getInventory();
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (stack.isEmpty()) {
                continue;
            }
            String id = Registries.ITEM.getId(stack.getItem()).getPath();
            for (String filter : filters) {
                if (id.contains(filter)) {
                    client.interactionManager.clickSlot(player.playerScreenHandler.syncId,
                            36 + slot, 1, SlotActionType.THROW, player);
                    delay = 4;
                    return;
                }
            }
        }
    }

    private List<String> filters() {
        List<String> result = new ArrayList<>();
        for (String part : junk.getValue().split(",")) {
            String trimmed = part.trim().toLowerCase(Locale.ROOT);
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result;
    }
}
