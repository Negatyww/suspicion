package dev.suspicion.module.hud;

import dev.suspicion.util.Fonts;

import dev.suspicion.config.Style;
import dev.suspicion.hud.HudElement;
import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.module.client.NickProtect;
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
        String nick = NickProtect.apply(client.player.getGameProfile().getName());

        String prefix = "Suspicion Client";
        String rest = " " + version + " | " + nick;
        Fonts.shadow(context, client.textRenderer, prefix, x, y, Style.accent());
        Fonts.shadow(context, client.textRenderer, rest, x + Fonts.width(client.textRenderer, prefix), y, 0xFF9A9A9A);
    }

    @Override
    public int hudWidth(MinecraftClient client) {
        return Fonts.width(client.textRenderer, "Suspicion Client 99.99.99 | GrzegorzCzarnuch");
    }

    @Override
    public int hudHeight(MinecraftClient client) {
        return 10;
    }
}
