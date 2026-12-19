package dev.suspicion.gui;

import dev.suspicion.util.Fonts;

import dev.suspicion.hud.HudElement;
import dev.suspicion.module.Module;
import dev.suspicion.module.ModuleManager;
import dev.suspicion.module.visual.Esp2D;
import dev.suspicion.render.VisualRenderer;
import dev.suspicion.util.NotificationManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class Hud {
    private Hud() {
    }

    public static void render(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) {
            return;
        }

        for (Module module : ModuleManager.INSTANCE.getModules()) {
            if (module.isEnabled() && module instanceof HudElement element && module.hasHudPosition()) {
                element.renderHud(context, client, module.getHudX(), module.getHudY(), tickDelta);
            }
        }

        NotificationManager.render(context, client);
        render2DEsp(context, client, tickDelta);
    }

    private static void render2DEsp(DrawContext context, MinecraftClient client, float tickDelta) {
        Esp2D module = ModuleManager.INSTANCE.get(Esp2D.class);
        if (module == null || !module.isEnabled() || client.world == null || client.player == null) {
            return;
        }

        Matrix4f projection = VisualRenderer.projection;
        Matrix4f view = VisualRenderer.view;
        if (projection == null || view == null) {
            return;
        }

        int screenWidth = context.getScaledWindowWidth();
        int screenHeight = context.getScaledWindowHeight();

        for (PlayerEntity player : client.world.getPlayers()) {
            if (player == client.player) {
                continue;
            }
            double distance = client.player.distanceTo(player);
            if (distance > module.getRange()) {
                continue;
            }

            Vec3d pos = player.getLerpedPos(tickDelta).add(0.0, player.getHeight() * 0.5, 0.0);
            Vector4f clip = new Vector4f((float) pos.x, (float) pos.y, (float) pos.z, 1.0f);
            view.transform(clip);
            projection.transform(clip);
            if (clip.w <= 0.01f) {
                continue;
            }

            float screenX = (clip.x / clip.w * 0.5f + 0.5f) * screenWidth;
            float screenY = (0.5f - clip.y / clip.w * 0.5f) * screenHeight;
            float size = Math.max(10.0f, Math.min(90.0f, 160.0f / (float) distance));

            int x1 = Math.round(screenX - size / 2.0f);
            int y1 = Math.round(screenY - size);
            int x2 = Math.round(screenX + size / 2.0f);
            int y2 = Math.round(screenY + size * 0.2f);
            if (x2 <= x1 || y2 <= y1) {
                continue;
            }

            context.fill(x1, y1, x2, y1 + 1, 0xFFFFFFFF);
            context.fill(x1, y2 - 1, x2, y2, 0xFFFFFFFF);
            context.fill(x1, y1, x1 + 1, y2, 0xFFFFFFFF);
            context.fill(x2 - 1, y1, x2, y2, 0xFFFFFFFF);

            String label = player.getName().getString() + " " + (int) distance + "m";
            Fonts.shadow(context, client.textRenderer, label, x1, y1 - 10, 0xFFFFFFFF);
        }
    }
}
