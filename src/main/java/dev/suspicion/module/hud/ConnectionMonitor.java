package dev.suspicion.module.hud;

import dev.suspicion.util.Fonts;

import dev.suspicion.hud.HudElement;
import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerInfo;

public class ConnectionMonitor extends Module implements HudElement {
    public ConnectionMonitor() {
        super("Connection Monitor", Category.HUD);
        setHudPosition(8, 322);
    }

    @Override
    public void renderHud(DrawContext context, MinecraftClient client, int x, int y, float tickDelta) {
        int ping = 0;
        String server = "Singleplayer";
        if (client.getNetworkHandler() != null && client.player != null) {
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            ping = entry == null ? 0 : entry.getLatency();
            ServerInfo info = client.getCurrentServerEntry();
            server = info == null ? "Local" : info.address;
        }

        Fonts.shadow(context, client.textRenderer, "Ping: " + ping + "ms | " + server, x, y, 0xFFFFFFFF);
    }

    @Override
    public int hudWidth(MinecraftClient client) {
        return Fonts.width(client.textRenderer, "Ping: 999ms | 255.255.255.255:25565");
    }

    @Override
    public int hudHeight(MinecraftClient client) {
        return 10;
    }
}
