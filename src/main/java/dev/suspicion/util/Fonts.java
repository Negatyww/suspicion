package dev.suspicion.util;

import dev.suspicion.module.ModuleManager;
import dev.suspicion.module.client.GuiSettings;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

public final class Fonts {
    private static final Map<Integer, Identifier> IDS = new HashMap<>();

    private Fonts() {
    }

    public static int currentSize() {
        GuiSettings module = ModuleManager.INSTANCE.get(GuiSettings.class);
        return module == null ? 10 : module.getFontSizeInt();
    }

    public static Identifier fontId(int size) {
        return IDS.computeIfAbsent(size, value -> new Identifier("suspicion", "poppins_" + value));
    }

    public static Text text(String value) {
        return Text.literal(value).setStyle(Style.EMPTY.withFont(fontId(currentSize())));
    }

    public static void shadow(DrawContext context, TextRenderer textRenderer, String value, int x, int y, int color) {
        context.drawTextWithShadow(textRenderer, text(value), x, y, color);
    }

    public static int width(TextRenderer textRenderer, String value) {
        return textRenderer.getWidth(text(value));
    }
}
