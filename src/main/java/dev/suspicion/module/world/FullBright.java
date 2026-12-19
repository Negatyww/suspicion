package dev.suspicion.module.world;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;

public class FullBright extends Module {
    private double previousGamma = 0.5;

    public FullBright() {
        super("FullBright", Category.WORLD);
    }

    @Override
    protected void onEnable() {
        MinecraftClient client = MinecraftClient.getInstance();
        previousGamma = client.options.getGamma().getValue();
        client.options.getGamma().setValue(1.0);
    }

    @Override
    protected void onDisable() {
        MinecraftClient.getInstance().options.getGamma().setValue(previousGamma);
    }

    @Override
    public void onTick(MinecraftClient client) {
        client.options.getGamma().setValue(1.0);
    }
}
