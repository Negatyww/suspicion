package dev.suspicion.module.other;

import dev.suspicion.gui.SuspicionScreen;
import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.module.ModuleManager;
import dev.suspicion.util.NotificationManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public class SelfDestruct extends Module {
    public static boolean controlsHidden;

    public SelfDestruct() {
        super("SelfDestruct", Category.CLIENT);
    }

    @Override
    protected void onEnable() {
        controlsHidden = true;
        for (Module module : ModuleManager.INSTANCE.getModules()) {
            if (module != this) {
                module.setEnabled(false);
                module.setKeyBind(-1);
            }
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.currentScreen instanceof SuspicionScreen) {
            client.setScreen(null);
        }
        if (client.player != null) {
            client.player.sendMessage(Text.literal("[Suspicion] All modules disabled"), true);
        }
        NotificationManager.notify("All modules disabled");

        setEnabled(false);
    }
}
