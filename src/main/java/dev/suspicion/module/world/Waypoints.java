package dev.suspicion.module.world;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.setting.StringSetting;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

public class Waypoints extends Module {
    private final StringSetting points = add(new StringSetting(
            "Points", "Format: nazwa:x:y:z;nazwa2:x:y:z (dodasz komenda /suspicion waypoint add <nazwa>)", ""));

    private String cachedValue;
    private List<Waypoint> cached = List.of();

    public Waypoints() {
        super("Waypoints", Category.WORLD);
    }

    public void addWaypoint(String name, Vec3d pos) {
        String entry = name + ":" + Math.round(pos.x) + ":" + Math.round(pos.y) + ":" + Math.round(pos.z);
        String value = points.getValue();
        points.setValue(value.isEmpty() ? entry : value + ";" + entry);
    }

    public void clearWaypoints() {
        points.setValue("");
    }

    public List<Waypoint> getWaypoints() {
        String value = points.getValue();
        if (!value.equals(cachedValue)) {
            cachedValue = value;
            cached = parse(value);
        }
        return cached;
    }

    private static List<Waypoint> parse(String value) {
        List<Waypoint> result = new ArrayList<>();
        for (String entry : value.split(";")) {
            String trimmed = entry.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] parts = trimmed.split(":");
            if (parts.length < 4) {
                continue;
            }
            try {
                result.add(new Waypoint(parts[0],
                        new Vec3d(Double.parseDouble(parts[1]),
                                Double.parseDouble(parts[2]),
                                Double.parseDouble(parts[3]))));
            } catch (NumberFormatException ignored) {
            }
        }
        return result;
    }

    public record Waypoint(String name, Vec3d pos) {
    }
}
