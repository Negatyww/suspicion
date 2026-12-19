package dev.suspicion.module.world;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.Registries;

public class XRay extends Module {
    public XRay() {
        super("XRay", Category.WORLD);
    }

    @Override
    protected void onEnable() {
        reloadChunks();
    }

    @Override
    protected void onDisable() {
        reloadChunks();
    }

    private static void reloadChunks() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.worldRenderer != null) {
            client.worldRenderer.reload();
        }
    }

    public static boolean active() {
        XRay module = dev.suspicion.module.ModuleManager.INSTANCE.get(XRay.class);
        return module != null && module.isEnabled();
    }

    public static boolean isVisible(BlockState state) {
        if (state.isAir()) {
            return false;
        }
        String id = Registries.BLOCK.getId(state.getBlock()).getPath();
        return id.contains("_ore") || id.equals("ancient_debris");
    }
}
