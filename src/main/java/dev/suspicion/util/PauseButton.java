package dev.suspicion.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;

public final class PauseButton {
    public static final int HEIGHT = 20;

    private PauseButton() {
    }

    public static int[] bounds(Screen screen) {
        int bestY = -1;
        ButtonWidget lowest = null;
        for (Element element : screen.children()) {
            if (element instanceof ButtonWidget button && button.getY() > bestY) {
                bestY = button.getY();
                lowest = button;
            }
        }
        if (lowest == null) {
            return null;
        }
        int screenHeight = MinecraftClient.getInstance().getWindow().getScaledHeight();
        int y = Math.min(lowest.getY() + lowest.getHeight() + 4, screenHeight - HEIGHT - 4);
        return new int[]{lowest.getX(), y, lowest.getWidth(), HEIGHT};
    }
}
