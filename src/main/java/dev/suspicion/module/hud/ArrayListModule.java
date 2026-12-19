package dev.suspicion.module.hud;

import dev.suspicion.util.Fonts;

import dev.suspicion.config.Style;
import dev.suspicion.hud.HudElement;
import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public class ArrayListModule extends Module implements HudElement {
    public ArrayListModule() {
        super("ArrayList", Category.HUD);
        setHudPosition(8, 22);
        setEnabled(true);
    }

    @Override
    public void renderHud(DrawContext context, MinecraftClient client, int x, int y, float tickDelta) {
        List<Module> shown = shownModules();
        if (shown.isEmpty()) {
            return;
        }
        int width = maxWidth(client, shown);
        int height = shown.size() * 10;

        context.fill(x - 4, y - 4, x + width + 4, y + height, 0xA0000000);
        context.fill(x - 4, y - 4, x - 3, y + height, Style.accent());

        int rowY = y;
        for (Module module : shown) {
            Fonts.shadow(context, client.textRenderer, module.getName(), x, rowY, 0xFFFFFFFF);
            rowY += 10;
        }
    }

    @Override
    public int hudWidth(MinecraftClient client) {
        return maxWidth(client, shownModules());
    }

    @Override
    public int hudHeight(MinecraftClient client) {
        return Math.max(10, shownModules().size() * 10);
    }

    private static List<Module> shownModules() {
        List<Module> result = new ArrayList<>();
        for (Module module : ModuleManager.INSTANCE.getEnabled()) {
            if (module instanceof ArrayListModule || module instanceof Watermark) {
                continue;
            }
            result.add(module);
        }
        return result;
    }

    private static int maxWidth(MinecraftClient client, List<Module> modules) {
        int width = 0;
        for (Module module : modules) {
            width = Math.max(width, Fonts.width(client.textRenderer, module.getName()));
        }
        return width;
    }
}
