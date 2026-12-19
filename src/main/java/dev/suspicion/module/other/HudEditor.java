package dev.suspicion.module.other;

import dev.suspicion.gui.HudEditorScreen;
import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;

public class HudEditor extends Module {
    public HudEditor() {
        super("HUD Editor", Category.CLIENT);
    }

    @Override
    protected void onEnable() {
        MinecraftClient.getInstance().setScreen(new HudEditorScreen());
        setEnabled(false);
    }
}
