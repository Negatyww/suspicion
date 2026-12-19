package dev.suspicion.module.world;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.module.ModuleManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;

import java.util.Set;

public class CaveFinder extends Module {
    private static final Set<Block> HIDDEN = Set.of(
            Blocks.STONE, Blocks.DEEPSLATE, Blocks.DIRT, Blocks.GRASS_BLOCK, Blocks.GRAVEL,
            Blocks.ANDESITE, Blocks.DIORITE, Blocks.GRANITE, Blocks.TUFF, Blocks.NETHERRACK,
            Blocks.SANDSTONE, Blocks.COBBLESTONE, Blocks.BEDROCK, Blocks.CLAY, Blocks.SNOW_BLOCK,
            Blocks.MAGMA_BLOCK, Blocks.BLACKSTONE, Blocks.BASALT, Blocks.CALCITE, Blocks.DRIPSTONE_BLOCK
    );

    public CaveFinder() {
        super("CaveFinder", Category.WORLD);
    }

    @Override
    protected void onEnable() {
        XRay.reloadChunks();
    }

    @Override
    protected void onDisable() {
        XRay.reloadChunks();
    }

    public static boolean active() {
        CaveFinder module = ModuleManager.INSTANCE.get(CaveFinder.class);
        return module != null && module.isEnabled();
    }

    public static boolean isVisible(BlockState state) {
        return !HIDDEN.contains(state.getBlock());
    }
}
