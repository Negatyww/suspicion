package dev.suspicion.module.hud;

import dev.suspicion.util.Fonts;

import dev.suspicion.hud.HudElement;
import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class FpsCounter extends Module implements HudElement {
    public FpsCounter() {
        super("FPS", Category.HUD);
        setHudPosition(8, 120);
    }

    @Override
    public void renderHud(DrawContext context, MinecraftClient client, int x, int y, float tickDelta) {
        Fonts.shadow(context, client.textRenderer, "FPS: " + client.getCurrentFps(), x, y, 0xFFFFFFFF);
    }

    @Override
    public int hudWidth(MinecraftClient client) {
        return Fonts.width(client.textRenderer, "FPS: 999");
    }

    @Override
    public int hudHeight(MinecraftClient client) {
        return 10;
    }
}
