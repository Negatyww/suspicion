package dev.suspicion.module.hud;

import dev.suspicion.util.Fonts;

import dev.suspicion.hud.HudElement;
import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.text.Text;

public class PotionEffects extends Module implements HudElement {
    public PotionEffects() {
        super("Potion Effects", Category.HUD);
        setHudPosition(8, 240);
    }

    @Override
    public void renderHud(DrawContext context, MinecraftClient client, int x, int y, float tickDelta) {
        if (client.player == null) {
            return;
        }
        int rowY = y;
        for (StatusEffectInstance effect : client.player.getStatusEffects()) {
            String name = Text.translatable(effect.getTranslationKey()).getString();
            String text = name + " " + (effect.getAmplifier() + 1) + " (" + effect.getDuration() / 20 + "s)";
            Fonts.shadow(context, client.textRenderer, text, x, rowY, 0xFFFFFFFF);
            rowY += 10;
        }
    }

    @Override
    public int hudWidth(MinecraftClient client) {
        return Fonts.width(client.textRenderer, "Potion Effect 9 (999s)");
    }

    @Override
    public int hudHeight(MinecraftClient client) {
        if (client.player == null) {
            return 10;
        }
        return Math.max(10, client.player.getStatusEffects().size() * 10);
    }
}
