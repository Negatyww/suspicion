package dev.suspicion.render;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.suspicion.module.ModuleManager;
import dev.suspicion.module.visual.Chams;
import dev.suspicion.module.visual.ChestESP;
import dev.suspicion.module.visual.ChinaHat;
import dev.suspicion.module.visual.Esp3D;
import dev.suspicion.module.visual.ItemESP;
import dev.suspicion.module.visual.NameTags;
import dev.suspicion.module.visual.PlayerESP;
import dev.suspicion.module.visual.StorageESP;
import dev.suspicion.module.visual.Tracers;
import dev.suspicion.module.world.Search;
import dev.suspicion.module.world.Waypoints;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public final class VisualRenderer {
    public static Matrix4f projection;
    public static Matrix4f view;

    private VisualRenderer() {
    }

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(VisualRenderer::onWorldRender);
    }

    private static void onWorldRender(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null || context.world() == null) {
            return;
        }

        Vec3d camPos = context.camera().getPos();
        MatrixStack matrices = context.matrixStack();

        Matrix4f base = new Matrix4f(matrices.peek().getPositionMatrix());
        view = base.translate((float) -camPos.x, (float) -camPos.y, (float) -camPos.z);
        projection = new Matrix4f(context.projectionMatrix());

        PlayerESP playerEsp = ModuleManager.INSTANCE.get(PlayerESP.class);
        Esp3D esp3D = ModuleManager.INSTANCE.get(Esp3D.class);
        Tracers tracers = ModuleManager.INSTANCE.get(Tracers.class);
        Chams chams = ModuleManager.INSTANCE.get(Chams.class);
        ChinaHat chinaHat = ModuleManager.INSTANCE.get(ChinaHat.class);
        NameTags nameTags = ModuleManager.INSTANCE.get(NameTags.class);

        boolean anyLines = (playerEsp != null && playerEsp.isEnabled())
                || (esp3D != null && esp3D.isEnabled())
                || (tracers != null && tracers.isEnabled())
                || (chinaHat != null && chinaHat.isEnabled());

        VertexConsumerProvider.Immediate consumers = client.getBufferBuilders().getEntityVertexConsumers();

        matrices.push();
        matrices.translate(-camPos.x, -camPos.y, -camPos.z);

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();

        if (anyLines) {
            VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());
            for (Entity entity : client.world.getEntities()) {
                if (!(entity instanceof LivingEntity living) || living == client.player) {
                    continue;
                }
                double distance = client.player.distanceTo(living);
                Box box = living.getBoundingBox();

                if (playerEsp != null && playerEsp.isEnabled()
                        && living instanceof PlayerEntity && distance <= playerEsp.getRange()) {
                    WorldRenderer.drawBox(matrices, lines, box, 1.0f, 1.0f, 1.0f, 1.0f);
                }
                if (esp3D != null && esp3D.isEnabled() && distance <= esp3D.getRange()) {
                    WorldRenderer.drawBox(matrices, lines, box.expand(0.1), 0.65f, 0.65f, 0.65f, 1.0f);
                }
                if (tracers != null && tracers.isEnabled() && distance <= tracers.getRange()) {
                    drawLine(lines, matrices, camPos,
                            living.getPos().add(0.0, living.getHeight() / 2.0, 0.0),
                            1.0f, 1.0f, 1.0f, 1.0f);
                }
                if (chinaHat != null && chinaHat.isEnabled()
                        && living instanceof PlayerEntity && distance <= chinaHat.getRange()) {
                    drawChinaHat(lines, matrices, living, 1.0f, 1.0f, 1.0f, 1.0f);
                }
            }

            ItemESP itemEsp = ModuleManager.INSTANCE.get(ItemESP.class);
            if (itemEsp != null && itemEsp.isEnabled()) {
                for (Entity entity : client.world.getEntities()) {
                    if (entity instanceof ItemEntity item
                            && client.player.distanceTo(item) <= itemEsp.getRange()) {
                        WorldRenderer.drawBox(matrices, lines, item.getBoundingBox(), 1.0f, 1.0f, 1.0f, 1.0f);
                    }
                }
            }

            ChestESP chestEsp = ModuleManager.INSTANCE.get(ChestESP.class);
            if (chestEsp != null && chestEsp.isEnabled()) {
                for (BlockPos pos : chestEsp.getPositions()) {
                    WorldRenderer.drawBox(matrices, lines, boxAt(pos), 1.0f, 1.0f, 1.0f, 1.0f);
                }
            }

            StorageESP storageEsp = ModuleManager.INSTANCE.get(StorageESP.class);
            if (storageEsp != null && storageEsp.isEnabled()) {
                for (BlockPos pos : storageEsp.getPositions()) {
                    WorldRenderer.drawBox(matrices, lines, boxAt(pos), 0.7f, 0.7f, 0.7f, 1.0f);
                }
            }

            Search search = ModuleManager.INSTANCE.get(Search.class);
            if (search != null && search.isEnabled()) {
                for (BlockPos pos : search.getPositions()) {
                    WorldRenderer.drawBox(matrices, lines, boxAt(pos), 0.4f, 0.9f, 1.0f, 1.0f);
                }
            }

            Waypoints waypoints = ModuleManager.INSTANCE.get(Waypoints.class);
            if (waypoints != null && waypoints.isEnabled()) {
                for (Waypoints.Waypoint waypoint : waypoints.getWaypoints()) {
                    WorldRenderer.drawBox(matrices, lines,
                            boxAt(BlockPos.ofFloored(waypoint.pos())), 0.6f, 0.6f, 1.0f, 1.0f);
                    drawLine(lines, matrices, waypoint.pos().add(0.0, -2.0, 0.0),
                            waypoint.pos().add(0.0, 4.0, 0.0), 0.6f, 0.6f, 1.0f, 1.0f);
                }
            }

            consumers.draw(RenderLayer.getLines());
        }

        if (chams != null && chams.isEnabled()) {
            VertexConsumer filled = consumers.getBuffer(RenderLayer.getDebugFilledBox());
            for (Entity entity : client.world.getEntities()) {
                if (!(entity instanceof LivingEntity living) || living == client.player) {
                    continue;
                }
                if (client.player.distanceTo(living) > chams.getRange()) {
                    continue;
                }
                Box box = living.getBoundingBox().expand(0.05);
                WorldRenderer.renderFilledBox(matrices, filled,
                        box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ,
                        1.0f, 1.0f, 1.0f, 0.25f);
            }
            consumers.draw(RenderLayer.getDebugFilledBox());
        }

        if (nameTags != null && nameTags.isEnabled()) {
            for (Entity entity : client.world.getEntities()) {
                if (!(entity instanceof LivingEntity living) || living == client.player) {
                    continue;
                }
                if (client.player.distanceTo(living) > nameTags.getRange()) {
                    continue;
                }
                Vec3d pos = living.getLerpedPos(context.tickDelta())
                        .add(0.0, living.getHeight() + 0.5, 0.0);
                drawWorldText(client, consumers, matrices, camPos, pos, living.getName().getString());
            }
            consumers.draw();
        }

        Waypoints waypointNames = ModuleManager.INSTANCE.get(Waypoints.class);
        if (waypointNames != null && waypointNames.isEnabled()) {
            for (Waypoints.Waypoint waypoint : waypointNames.getWaypoints()) {
                drawWorldText(client, consumers, matrices, camPos,
                        waypoint.pos().add(0.0, 1.2, 0.0), waypoint.name());
            }
            consumers.draw();
        }

        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        matrices.pop();
    }

    private static Box boxAt(BlockPos pos) {
        return new Box(pos.getX(), pos.getY(), pos.getZ(),
                pos.getX() + 1.0, pos.getY() + 1.0, pos.getZ() + 1.0);
    }

    private static void drawWorldText(MinecraftClient client, VertexConsumerProvider.Immediate consumers,
                                      MatrixStack matrices, Vec3d camPos, Vec3d pos, String text) {
        TextRenderer textRenderer = client.textRenderer;
        matrices.push();
        matrices.translate(pos.x - camPos.x, pos.y - camPos.y, pos.z - camPos.z);
        matrices.multiply(client.gameRenderer.getCamera().getRotation());
        matrices.scale(-0.025f, -0.025f, 0.025f);
        textRenderer.draw(text, -textRenderer.getWidth(text) / 2.0f, 0.0f, 0xFFFFFFFF, false,
                matrices.peek().getPositionMatrix(), consumers,
                TextRenderer.TextLayerType.SEE_THROUGH, 0x55000000, 0xF000F0);
        matrices.pop();
    }

    private static void drawLine(VertexConsumer vertices, MatrixStack matrices,
                                 Vec3d start, Vec3d end, float r, float g, float b, float a) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        Vec3d direction = end.subtract(start).normalize();
        float nx = (float) direction.x;
        float ny = (float) direction.y;
        float nz = (float) direction.z;

        vertices.vertex(matrix, (float) start.x, (float) start.y, (float) start.z)
                .color(r, g, b, a).normal(nx, ny, nz);
        vertices.vertex(matrix, (float) end.x, (float) end.y, (float) end.z)
                .color(r, g, b, a).normal(nx, ny, nz);
    }

    private static void drawChinaHat(VertexConsumer vertices, MatrixStack matrices, Entity entity,
                                     float r, float g, float b, float a) {
        double centerX = entity.getX();
        double centerY = entity.getY() + entity.getHeight() + 0.05;
        double centerZ = entity.getZ();
        double radius = 0.35;
        double height = 0.4;
        int segments = 16;

        Vec3d apex = new Vec3d(centerX, centerY + height, centerZ);
        Vec3d previous = null;
        for (int i = 0; i <= segments; i++) {
            double angle = Math.PI * 2.0 * i / segments;
            Vec3d point = new Vec3d(centerX + Math.cos(angle) * radius, centerY, centerZ + Math.sin(angle) * radius);
            if (previous != null) {
                drawLine(vertices, matrices, previous, point, r, g, b, a);
            }
            drawLine(vertices, matrices, point, apex, r, g, b, a);
            previous = point;
        }
    }
}
