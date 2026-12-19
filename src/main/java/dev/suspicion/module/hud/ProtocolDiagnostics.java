package dev.suspicion.module.hud;

import dev.suspicion.hud.HudElement;
import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ServerInfo;

public class ProtocolDiagnostics extends Module implements HudElement {
    public ProtocolDiagnostics() {
        super("Protocol Diagnostics", Category.HUD);
        setHudPosition(8, 346);
    }

    @Override
    public void renderHud(DrawContext context, MinecraftClient client, int x, int y, float tickDelta) {
        int protocol = SharedConstants.getGameVersion().getProtocolVersion();
        String server = "Singleplayer";
        ServerInfo info = client.getCurrentServerEntry();
        if (info != null) {
            server = info.address;
        }
        String text = "MC " + SharedConstants.getGameVersion().getName() + " | proto " + protocol + " | " + server;
        context.drawTextWithShadow(client.textRenderer, text, x, y, 0xFFFFFFFF);
    }

    @Override
    public int hudWidth(MinecraftClient client) {
        return client.textRenderer.getWidth("MC 1.20.1 | proto 763 | 255.255.255.255:25565");
    }

    @Override
    public int hudHeight(MinecraftClient client) {
        return 10;
    }
}
