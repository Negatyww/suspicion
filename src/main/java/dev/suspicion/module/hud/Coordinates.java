package dev.suspicion.module.hud;

import dev.suspicion.util.Fonts;

import dev.suspicion.hud.HudElement;
import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;

import java.util.Locale;

public class Coordinates extends Module implements HudElement {
    public Coordinates() {
        super("Coordinates", Category.HUD);
        setHudPosition(8, 210);
    }

    @Override
    public void renderHud(DrawContext context, MinecraftClient client, int x, int y, float tickDelta) {
        PlayerEntity player = client.player;
        if (player == null) {
            return;
        }
        String text = String.format(Locale.ROOT, "XYZ: %.1f / %.1f / %.1f",
                player.getX(), player.getY(), player.getZ());
        Fonts.shadow(context, client.textRenderer, text, x, y, 0xFFFFFFFF);
    }

    @Override
    public int hudWidth(MinecraftClient client) {
        return Fonts.width(client.textRenderer, "XYZ: -9999.9 / -999.9 / -9999.9");
    }

    @Override
    public int hudHeight(MinecraftClient client) {
        return 10;
    }
}
