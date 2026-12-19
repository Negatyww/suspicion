package dev.suspicion.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Util;

import java.util.ArrayDeque;
import java.util.Deque;

public final class HudStats {
    private static final Deque<Long> CLICKS = new ArrayDeque<>();
    private static boolean lastAttackPressed;

    private HudStats() {
    }

    public static void tick(MinecraftClient client) {
        boolean pressed = client.options.attackKey.isPressed();
        if (pressed && !lastAttackPressed && client.currentScreen == null) {
            CLICKS.addLast(Util.getMeasuringTimeMs());
        }
        lastAttackPressed = pressed;

        long now = Util.getMeasuringTimeMs();
        while (!CLICKS.isEmpty() && now - CLICKS.peekFirst() > 1000L) {
            CLICKS.removeFirst();
        }
    }

    public static int cps() {
        return CLICKS.size();
    }
}
