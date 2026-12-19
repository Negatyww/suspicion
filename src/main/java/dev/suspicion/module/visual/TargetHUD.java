package dev.suspicion.module.visual;

import dev.suspicion.util.Fonts;

import dev.suspicion.config.Style;
import dev.suspicion.hud.HudElement;
import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.util.TargetUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;

public class TargetHUD extends Module implements HudElement {
    private static final int WIDTH = 120;

    public TargetHUD() {
        super("TargetHUD", Category.VISUALS);
        setHudPosition(8, 350);
    }

    @Override
    public void renderHud(DrawContext context, MinecraftClient client, int x, int y, float tickDelta) {
        if (client.player == null || client.world == null) {
            return;
        }
        LivingEntity target = null;
        if (client.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity living) {
            target = living;
        } else {
            target = TargetUtil.findNearest(client, client.player, 6.0);
        }
        if (target == null) {
            return;
        }

        float health = Math.max(0.0f, target.getHealth());
        float ratio = Math.min(1.0f, health / Math.max(1.0f, target.getMaxHealth()));

        context.fill(x - 4, y - 4, x + WIDTH + 4, y + 24, 0xA0000000);
        context.fill(x - 4, y - 4, x - 3, y + 24, Style.accent());
        Fonts.shadow(context, client.textRenderer, target.getName().getString(), x, y, 0xFFFFFFFF);
        context.fill(x, y + 10, x + WIDTH, y + 14, 0x40FFFFFF);
        context.fill(x, y + 10, x + (int) (WIDTH * ratio), y + 14, Style.accent());
        Fonts.shadow(context, client.textRenderer,
                String.format("%.1f HP", health), x, y + 15, 0xFF9A9A9A);
    }

    @Override
    public int hudWidth(MinecraftClient client) {
        return WIDTH;
    }

    @Override
    public int hudHeight(MinecraftClient client) {
        return 28;
    }
}
