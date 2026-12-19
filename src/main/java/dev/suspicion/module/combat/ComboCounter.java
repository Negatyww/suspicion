package dev.suspicion.module.combat;

import dev.suspicion.util.Fonts;

import dev.suspicion.hud.HudElement;
import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Util;
import net.minecraft.util.hit.EntityHitResult;

public class ComboCounter extends Module implements HudElement {
    private int combo;
    private long lastHit;
    private boolean wasAttack;

    public ComboCounter() {
        super("ComboCounter", Category.COMBAT);
        setHudPosition(8, 330);
    }

    @Override
    public void onTick(MinecraftClient client) {
        if (client.currentScreen != null) {
            return;
        }
        boolean attack = client.options.attackKey.isPressed();
        if (attack && !wasAttack && client.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity) {
            combo++;
            lastHit = Util.getMeasuringTimeMs();
        }
        wasAttack = attack;

        if (combo > 0 && Util.getMeasuringTimeMs() - lastHit > 3000L) {
            combo = 0;
        }
    }

    @Override
    public void renderHud(DrawContext context, MinecraftClient client, int x, int y, float tickDelta) {
        if (combo <= 0) {
            return;
        }
        Fonts.shadow(context, client.textRenderer, "Combo: " + combo, x, y, 0xFFFFFFFF);
    }

    @Override
    public int hudWidth(MinecraftClient client) {
        return Fonts.width(client.textRenderer, "Combo: 999");
    }

    @Override
    public int hudHeight(MinecraftClient client) {
        return 10;
    }
}
