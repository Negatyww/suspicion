package dev.suspicion.module.hud;

import dev.suspicion.util.Fonts;

import dev.suspicion.hud.HudElement;
import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class ArmorStatus extends Module implements HudElement {
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    public ArmorStatus() {
        super("Armor Status", Category.HUD);
        setHudPosition(8, 280);
    }

    @Override
    public void renderHud(DrawContext context, MinecraftClient client, int x, int y, float tickDelta) {
        if (client.player == null) {
            return;
        }
        int rowY = y;
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = client.player.getEquippedStack(slot);
            if (stack.isEmpty()) {
                continue;
            }
            String text = stack.getName().getString();
            if (stack.isDamageable()) {
                text += " " + (stack.getMaxDamage() - stack.getDamage());
            }
            Fonts.shadow(context, client.textRenderer, text, x, rowY, 0xFFFFFFFF);
            rowY += 10;
        }
    }

    @Override
    public int hudWidth(MinecraftClient client) {
        return Fonts.width(client.textRenderer, "Diamond Chestplate 9999");
    }

    @Override
    public int hudHeight(MinecraftClient client) {
        if (client.player == null) {
            return 10;
        }
        int count = 0;
        for (EquipmentSlot slot : SLOTS) {
            if (!client.player.getEquippedStack(slot).isEmpty()) {
                count++;
            }
        }
        return Math.max(10, count * 10);
    }
}
