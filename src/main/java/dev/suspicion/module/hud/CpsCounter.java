package dev.suspicion.module.hud;

import dev.suspicion.util.Fonts;

import dev.suspicion.hud.HudElement;
import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.util.HudStats;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class CpsCounter extends Module implements HudElement {
    public CpsCounter() {
        super("CPS", Category.HUD);
        setHudPosition(8, 132);
    }

    @Override
    public void renderHud(DrawContext context, MinecraftClient client, int x, int y, float tickDelta) {
        Fonts.shadow(context, client.textRenderer, "CPS: " + HudStats.cps(), x, y, 0xFFFFFFFF);
    }

    @Override
    public int hudWidth(MinecraftClient client) {
        return Fonts.width(client.textRenderer, "CPS: 99");
    }

    @Override
    public int hudHeight(MinecraftClient client) {
        return 10;
    }
}
