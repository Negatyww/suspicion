package dev.suspicion.module;

import dev.suspicion.module.client.*;
import dev.suspicion.module.combat.*;
import dev.suspicion.module.hud.*;
import dev.suspicion.module.movement.*;
import dev.suspicion.module.other.*;
import dev.suspicion.module.player.*;
import dev.suspicion.module.visual.*;
import dev.suspicion.module.world.*;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    public static final ModuleManager INSTANCE = new ModuleManager();

    private final List<Module> modules = new ArrayList<>();

    private ModuleManager() {
        // Combat
        register(new KillAura());
        register(new AutoClicker());
        register(new AimAssist());
        register(new TriggerBot());
        register(new Criticals());
        register(new HitSelect());
        register(new Hypergamy());
        register(new AutoBlock());
        register(new TargetStrafe());
        register(new Reach());
        register(new Velocity());
        register(new AntiKnockback());
        register(new ComboCounter());

        // Visuals
        register(new PlayerESP());
        register(new Esp2D());
        register(new Esp3D());
        register(new Tracers());
        register(new Chams());
        register(new NameTags());
        register(new ChinaHat());
        register(new GlowESP());
        register(new ItemESP());
        register(new ChestESP());
        register(new StorageESP());
        register(new TargetHUD());

        // Movement
        register(new Sprint());
        register(new ToggleSprint());
        register(new AirJump());
        register(new SafeWalk());
        register(new Timer());
        register(new Eagle());
        register(new Spider());
        register(new Jesus());
        register(new Step());
        register(new InventoryMove());
        register(new NoSlow());
        register(new Fly());

        // Player
        register(new AutoTool());
        register(new FastPlace());
        register(new AutoTotem());
        register(new AutoArmor());
        register(new AutoPot());
        register(new ChestStealer());
        register(new AutoSoup());
        register(new FastBreak());
        register(new InventoryCleaner());

        // World
        register(new FullBright());
        register(new XRay());
        register(new Search());
        register(new Scaffold());
        register(new CaveFinder());
        register(new Freecam());
        register(new Waypoints());

        // HUD
        register(new Watermark());
        register(new ArrayListModule());
        register(new FpsCounter());
        register(new CpsCounter());
        register(new Keystrokes());
        register(new Coordinates());
        register(new PingDisplay());
        register(new PotionEffects());
        register(new ArmorStatus());
        register(new SessionInfo());
        register(new ConnectionMonitor());
        register(new LagDiagnostics());
        register(new ProtocolDiagnostics());

        // Client
        register(new SelfDestruct());
        register(new HudEditor());
        register(new Notifications());
        register(new NickProtect());
        register(new GuiSettings());
        register(new FriendsList());
        register(new TargetList());
    }

    public void register(Module module) {
        modules.add(module);
    }

    public <T extends Module> T get(Class<T> type) {
        for (Module module : modules) {
            if (type.isInstance(module)) {
                return type.cast(module);
            }
        }
        return null;
    }

    public void tick(MinecraftClient client) {
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.onTick(client);
            }
        }
    }

    public List<Module> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public List<Module> getByCategory(Category category) {
        List<Module> result = new ArrayList<>();
        for (Module module : modules) {
            if (module.getCategory() == category) {
                result.add(module);
            }
        }
        return result;
    }

    public List<Module> getEnabled() {
        List<Module> result = new ArrayList<>();
        for (Module module : modules) {
            if (module.isEnabled()) {
                result.add(module);
            }
        }
        return result;
    }
}
