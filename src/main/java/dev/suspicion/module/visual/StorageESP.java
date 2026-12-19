package dev.suspicion.module.visual;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.setting.DoubleSetting;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

public class StorageESP extends Module {
    private final DoubleSetting range = add(new DoubleSetting("Range", "Zasieg (bloki)", 24.0, 8.0, 48.0));
    private final List<BlockPos> positions = new ArrayList<>();
    private int cooldown;

    public StorageESP() {
        super("StorageESP", Category.VISUALS);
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
        int radius = range.getValue().intValue();
        BlockPos center = client.player.getBlockPos();
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    pos.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    Block block = client.world.getBlockState(pos).getBlock();
                    if (isStorage(block)) {
                        positions.add(pos.toImmutable());
                    }
                }
            }
        }
    }

    private static boolean isStorage(Block block) {
        return block instanceof ShulkerBoxBlock
                || block == Blocks.FURNACE || block == Blocks.BLAST_FURNACE || block == Blocks.SMOKER
                || block == Blocks.HOPPER || block == Blocks.DISPENSER || block == Blocks.DROPPER
                || block == Blocks.BREWING_STAND || block == Blocks.CHISELED_BOOKSHELF;
    }

    public List<BlockPos> getPositions() {
        return positions;
    }

    @Override
    protected void onDisable() {
        positions.clear();
    }
}
