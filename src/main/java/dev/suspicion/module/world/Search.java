package dev.suspicion.module.world;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.setting.DoubleSetting;
import dev.suspicion.setting.StringSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Search extends Module {
    private final StringSetting query = add(new StringSetting("Block", "Fragment nazwy bloku (np. diamond)", "diamond"));
    private final DoubleSetting range = add(new DoubleSetting("Range", "Zasieg (bloki)", 24.0, 8.0, 48.0));
    private final List<BlockPos> positions = new ArrayList<>();
    private int cooldown;

    public Search() {
        super("Search", Category.WORLD);
    }

    @Override
    public void onTick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            return;
        }
        if (cooldown-- > 0) {
            return;
        }
        cooldown = 20;

        positions.clear();
        String value = query.getValue().toLowerCase(Locale.ROOT).trim();
        if (value.isEmpty()) {
            return;
        }

        int radius = range.getValue().intValue();
        BlockPos center = client.player.getBlockPos();
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    pos.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    String id = Registries.BLOCK.getId(client.world.getBlockState(pos).getBlock()).getPath();
                    if (id.contains(value)) {
                        positions.add(pos.toImmutable());
                    }
                }
            }
        }
    }

    public List<BlockPos> getPositions() {
        return positions;
    }

    @Override
    protected void onDisable() {
        positions.clear();
    }
}
