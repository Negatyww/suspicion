package dev.suspicion;

import dev.suspicion.command.SuspicionCommand;
import dev.suspicion.config.ConfigManager;
import dev.suspicion.gui.Hud;
import dev.suspicion.gui.SuspicionScreen;
import dev.suspicion.module.Module;
import dev.suspicion.module.ModuleManager;
import dev.suspicion.module.other.SelfDestruct;
import dev.suspicion.render.VisualRenderer;
import dev.suspicion.util.HudStats;
import dev.suspicion.util.NotificationManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

public class SuspicionClient implements ClientModInitializer {
    public static final KeyBinding MENU_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.suspicion.menu",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            "category.suspicion"
    ));

    private static final Map<Module, Boolean> KEY_STATES = new HashMap<>();

    @Override
    public void onInitializeClient() {
        ConfigManager.load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (MENU_KEY.wasPressed()) {
                if (!SelfDestruct.controlsHidden && client.currentScreen == null) {
                    client.setScreen(new SuspicionScreen());
                }
            }
            handleModuleBinds(client);
            HudStats.tick(client);
            ModuleManager.INSTANCE.tick(client);
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> ConfigManager.save());

        HudRenderCallback.EVENT.register(Hud::render);
        VisualRenderer.register();
        SuspicionCommand.register();
    }

    private static void handleModuleBinds(MinecraftClient client) {
        for (Module module : ModuleManager.INSTANCE.getModules()) {
            if (!module.hasKeyBind()) {
                continue;
            }
            boolean down = InputUtil.isKeyPressed(client.getWindow().getHandle(), module.getKeyBind());
            boolean wasDown = KEY_STATES.getOrDefault(module, false);
            if (down && !wasDown && client.currentScreen == null) {
                module.toggle();
                NotificationManager.notify(module.getName() + (module.isEnabled() ? " ON" : " OFF"));
            }
            KEY_STATES.put(module, down);
        }
    }
}
