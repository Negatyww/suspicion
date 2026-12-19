package dev.suspicion.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.suspicion.config.ConfigManager;
import dev.suspicion.module.ModuleManager;
import dev.suspicion.module.world.Waypoints;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.util.List;

public final class SuspicionCommand {
    private SuspicionCommand() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("suspicion")
                        .then(ClientCommandManager.literal("profile")
                                .then(ClientCommandManager.literal("save")
                                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                                .executes(context -> {
                                                    String name = StringArgumentType.getString(context, "name");
                                                    feedback(ConfigManager.saveProfile(name)
                                                            ? "Zapisano profil '" + name + "'"
                                                            : "Nie udalo sie zapisac profilu");
                                                    return 1;
                                                })))
                                .then(ClientCommandManager.literal("load")
                                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                                .executes(context -> {
                                                    String name = StringArgumentType.getString(context, "name");
                                                    feedback(ConfigManager.loadProfile(name)
                                                            ? "Wczytano profil '" + name + "'"
                                                            : "Profil '" + name + "' nie istnieje");
                                                    return 1;
                                                })))
                                .then(ClientCommandManager.literal("list").executes(context -> {
                                    List<String> profiles = ConfigManager.listProfiles();
                                    feedback(profiles.isEmpty()
                                            ? "Brak profili"
                                            : "Profile: " + String.join(", ", profiles));
                                    return 1;
                                })))
                        .then(ClientCommandManager.literal("waypoint")
                                .then(ClientCommandManager.literal("add")
                                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                                .executes(context -> {
                                                    String name = StringArgumentType.getString(context, "name");
                                                    Waypoints waypoints = ModuleManager.INSTANCE.get(Waypoints.class);
                                                    MinecraftClient client = MinecraftClient.getInstance();
                                                    if (waypoints != null && client.player != null) {
                                                        waypoints.addWaypoint(name, client.player.getPos());
                                                        feedback("Dodano waypoint '" + name + "'");
                                                    }
                                                    return 1;
                                                })))
                                .then(ClientCommandManager.literal("clear").executes(context -> {
                                    Waypoints waypoints = ModuleManager.INSTANCE.get(Waypoints.class);
                                    if (waypoints != null) {
                                        waypoints.clearWaypoints();
                                    }
                                    feedback("Wyczyszczono waypointy");
                                    return 1;
                                })))
                ));
    }

    private static void feedback(String message) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.sendMessage(Text.literal("[Suspicion] " + message), false);
        }
    }
}
