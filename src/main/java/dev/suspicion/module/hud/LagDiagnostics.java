package dev.suspicion.module.hud;

import dev.suspicion.hud.HudElement;
import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Util;

import java.util.Locale;

public class LagDiagnostics extends Module implements HudElement {
    private long lastTick;
    private double mspt;

    public LagDiagnostics() {
        super("Lag Diagnostics", Category.HUD);
        setHudPosition(8, 334);
    }

    @Override
    public void onTick(MinecraftClient client) {
        long now = Util.getMeasuringTimeMs();
        if (lastTick != 0L) {
            double sample = now - lastTick;
            mspt = mspt == 0.0 ? sample : mspt * 0.9 + sample * 0.1;
        }
        lastTick = now;
    }

    @Override
    public void renderHud(DrawContext context, MinecraftClient client, int x, int y, float tickDelta) {
        double tps = mspt <= 0.0 ? 20.0 : Math.min(20.0, 1000.0 / Math.max(mspt, 50.0));
        String text = String.format(Locale.ROOT, "MSPT: %.1f | TPS: %.1f", mspt, tps);
        context.drawTextWithShadow(client.textRenderer, text, x, y, 0xFFFFFFFF);
    }

    @Override
    public int hudWidth(MinecraftClient client) {
        return client.textRenderer.getWidth("MSPT: 99.9 | TPS: 20.0");
    }

    @Override
    public int hudHeight(MinecraftClient client) {
        return 10;
    }
}
