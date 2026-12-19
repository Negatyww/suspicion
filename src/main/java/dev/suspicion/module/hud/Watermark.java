package dev.suspicion.module.hud;

import dev.suspicion.config.Style;
import dev.suspicion.hud.HudElement;
import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class Watermark extends Module implements HudElement {
    public Watermark() {
        super("Watermark", Category.HUD);
        setHudPosition(8, 8);
        setEnabled(true);
    }

    @Override
    public void renderHud(DrawContext context, MinecraftClient client, int x, int y, float tickDelta) {
        if (client.player == null) {
            return;
        }
        String version = FabricLoader.getInstance().getModContainer("suspicion")
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("dev");
        String nick = client.player.getGameProfile().getName();

        String prefix = "Suspicion Client";
        String rest = " " + version + " | " + nick;
        context.drawTextWithShadow(client.textRenderer, prefix, x, y, Style.accent());
        context.drawTextWithShadow(client.textRenderer, rest, x + client.textRenderer.getWidth(prefix), y, 0xFF9A9A9A);
    }

    @Override
    public int hudWidth(MinecraftClient client) {
        return client.textRenderer.getWidth("Suspicion Client 99.99.99 | GrzegorzCzarnuch");
    }

    @Override
    public int hudHeight(MinecraftClient client) {
        return 10;
    }
}
