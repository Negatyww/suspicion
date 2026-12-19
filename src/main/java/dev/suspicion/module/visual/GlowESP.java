package dev.suspicion.module.visual;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.setting.DoubleSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

import java.util.HashSet;
import java.util.Set;

public class GlowESP extends Module {
    private final DoubleSetting range = add(new DoubleSetting("Range", "Zasieg (bloki)", 32.0, 8.0, 128.0));
    private final Set<Entity> glowing = new HashSet<>();

    public GlowESP() {
        super("GlowESP", Category.VISUALS);
    }

    @Override
    public void onTick(MinecraftClient client) {
        if (client.world == null || client.player == null) {
            return;
        }
        Set<Entity> current = new HashSet<>();
        for (Entity entity : client.world.getEntities()) {
            if (!(entity instanceof LivingEntity) || entity == client.player) {
                continue;
            }
            if (client.player.distanceTo(entity) > range.getValue()) {
                continue;
            }
            current.add(entity);
            entity.setGlowing(true);
        }
        for (Entity entity : glowing) {
            if (!current.contains(entity)) {
                entity.setGlowing(false);
            }
        }
        glowing.clear();
        glowing.addAll(current);
    }

    @Override
    protected void onDisable() {
        for (Entity entity : glowing) {
            entity.setGlowing(false);
        }
        glowing.clear();
    }
}
