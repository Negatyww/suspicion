package dev.suspicion.util;

import dev.suspicion.util.Fonts;

import dev.suspicion.config.Style;
import dev.suspicion.module.ModuleManager;
import dev.suspicion.module.client.Notifications;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.List;

public final class NotificationManager {
    private static final List<Notification> ITEMS = new ArrayList<>();

    private NotificationManager() {
    }

    public static void notify(String text) {
        Notifications module = ModuleManager.INSTANCE.get(Notifications.class);
        if (module == null || !module.isEnabled()) {
            return;
        }
        ITEMS.add(new Notification(text, Util.getMeasuringTimeMs() + 3000L));
    }

    public static void render(DrawContext context, MinecraftClient client) {
        if (ITEMS.isEmpty()) {
            return;
        }
        long now = Util.getMeasuringTimeMs();
        ITEMS.removeIf(item -> item.expiresAt() < now);

        int y = context.getScaledWindowHeight() - 20;
        for (int i = ITEMS.size() - 1; i >= 0; i--) {
            Notification item = ITEMS.get(i);
            int textWidth = Fonts.width(client.textRenderer, item.text());
            int x = context.getScaledWindowWidth() - textWidth - 12;

            context.fill(x - 4, y - 2, context.getScaledWindowWidth() - 4, y + 9, 0xAA000000);
            context.fill(x - 4, y - 2, x - 3, y + 9, Style.accent());
            Fonts.shadow(context, client.textRenderer, item.text(), x, y, 0xFFFFFFFF);
            y -= 12;
        }
    }

    private record Notification(String text, long expiresAt) {
    }
}
