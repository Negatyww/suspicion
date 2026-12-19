package dev.suspicion.module.hud;

import dev.suspicion.util.Fonts;

import dev.suspicion.config.Style;
import dev.suspicion.hud.HudElement;
import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class Keystrokes extends Module implements HudElement {
    public static final int CLUSTER_WIDTH = 46;
    public static final int CLUSTER_HEIGHT = 44;

    public Keystrokes() {
        super("Keystrokes", Category.HUD);
        setHudPosition(8, 150);
    }

    @Override
    public void renderHud(DrawContext context, MinecraftClient client, int x, int y, float tickDelta) {
        drawKey(context, client, x + 16, y, 14, 14, "W", client.options.forwardKey.isPressed());
        drawKey(context, client, x, y + 16, 14, 14, "A", client.options.leftKey.isPressed());
        drawKey(context, client, x + 16, y + 16, 14, 14, "S", client.options.backKey.isPressed());
        drawKey(context, client, x + 32, y + 16, 14, 14, "D", client.options.rightKey.isPressed());
        drawKey(context, client, x, y + 32, CLUSTER_WIDTH, 12, "SPACE", client.options.jumpKey.isPressed());
    }

    private static void drawKey(DrawContext context, MinecraftClient client,
                                int x, int y, int width, int height, String label, boolean pressed) {
        context.fill(x, y, x + width, y + height, pressed ? Style.accent() : 0x99000000);
        border(context, x, y, width, height, pressed ? Style.accent() : 0xFF555555);
        Fonts.shadow(context, client.textRenderer, label,
                x + (width - Fonts.width(client.textRenderer, label)) / 2,
                y + (height - 8) / 2,
                pressed ? 0xFF000000 : 0xFFFFFFFF);
    }

    private static void border(DrawContext context, int x, int y, int width, int height, int color) {
        context.fill(x, y, x + width, y + 1, color);
        context.fill(x, y + height - 1, x + width, y + height, color);
        context.fill(x, y, x + 1, y + height, color);
        context.fill(x + width - 1, y, x + width, y + height, color);
    }

    @Override
    public int hudWidth(MinecraftClient client) {
        return CLUSTER_WIDTH;
    }

    @Override
    public int hudHeight(MinecraftClient client) {
        return CLUSTER_HEIGHT;
    }
}
