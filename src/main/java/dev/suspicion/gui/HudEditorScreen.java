package dev.suspicion.gui;

import dev.suspicion.util.Fonts;

import dev.suspicion.config.Style;
import dev.suspicion.hud.HudElement;
import dev.suspicion.module.Module;
import dev.suspicion.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class HudEditorScreen extends Screen {
    private static final int GRAY = 0xFF9A9A9A;

    private Module dragging;
    private int offsetX;
    private int offsetY;

    public HudEditorScreen() {
        super(Text.literal("HUD Editor"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        context.fill(0, 0, width, height, 0x66000000);

        for (Module module : ModuleManager.INSTANCE.getModules()) {
            if (!(module instanceof HudElement element) || !module.hasHudPosition()) {
                continue;
            }
            int x = module.getHudX();
            int y = module.getHudY();
            element.renderHud(context, client, x, y, 0);
            outline(context, x, y, element.hudWidth(client), element.hudHeight(client));
        }

        String hint = "Drag elements with the mouse   |   ESC - done";
        Fonts.shadow(context, textRenderer, hint, 8, height - 20, GRAY);
    }

    private static void outline(DrawContext context, int x, int y, int width, int height) {
        int color = Style.translucentAccent(0x80);
        context.fill(x - 2, y - 2, x + width + 2, y - 1, color);
        context.fill(x - 2, y + height + 1, x + width + 2, y + height + 2, color);
        context.fill(x - 2, y - 2, x - 1, y + height + 2, color);
        context.fill(x + width + 1, y - 2, x + width + 2, y + height + 2, color);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        MinecraftClient client = MinecraftClient.getInstance();

        for (Module module : ModuleManager.INSTANCE.getModules()) {
            if (!(module instanceof HudElement element) || !module.hasHudPosition()) {
                continue;
            }
            int x = module.getHudX();
            int y = module.getHudY();
            if (mouseX >= x && mouseX < x + element.hudWidth(client)
                    && mouseY >= y && mouseY < y + element.hudHeight(client)) {
                dragging = module;
                offsetX = (int) mouseX - x;
                offsetY = (int) mouseY - y;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging == null) {
            return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        }
        dragging.setHudPosition(
                Math.max(0, (int) mouseX - offsetX),
                Math.max(0, (int) mouseY - offsetY)
        );
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (dragging != null) {
            dragging = null;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
