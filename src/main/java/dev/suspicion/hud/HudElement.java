package dev.suspicion.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public interface HudElement {
    void renderHud(DrawContext context, MinecraftClient client, int x, int y, float tickDelta);

    int hudWidth(MinecraftClient client);

    int hudHeight(MinecraftClient client);
}
