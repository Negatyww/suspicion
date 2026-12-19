package dev.suspicion.module.hud;

import dev.suspicion.util.Fonts;

import dev.suspicion.hud.HudElement;
import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class SessionInfo extends Module implements HudElement {
    private static final long START = System.currentTimeMillis();

    public SessionInfo() {
        super("Session Info", Category.HUD);
        setHudPosition(8, 310);
    }

    @Override
    public void renderHud(DrawContext context, MinecraftClient client, int x, int y, float tickDelta) {
        long elapsed = (System.currentTimeMillis() - START) / 1000L;
        String text = String.format("Session: %02d:%02d", elapsed / 60, elapsed % 60);
        Fonts.shadow(context, client.textRenderer, text, x, y, 0xFFFFFFFF);
    }

    @Override
    public int hudWidth(MinecraftClient client) {
        return Fonts.width(client.textRenderer, "Session: 999:59");
    }

    @Override
    public int hudHeight(MinecraftClient client) {
        return 10;
    }
}
