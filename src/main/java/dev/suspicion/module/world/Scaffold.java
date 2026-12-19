package dev.suspicion.module.world;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class Scaffold extends Module {
    private int delay;

    public Scaffold() {
        super("Scaffold", Category.WORLD);
    }

    @Override
    public void onTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null || client.interactionManager == null
                || client.currentScreen != null) {
            return;
        }
        if (delay-- > 0) {
            return;
        }

        BlockPos below = player.getBlockPos().down();
        if (!client.world.getBlockState(below).isAir()) {
            return;
        }
        BlockPos support = below.down();
        if (client.world.getBlockState(support).isAir()) {
            return;
        }

        PlayerInventory inventory = player.getInventory();
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem)) {
                continue;
            }
            inventory.selectedSlot = slot;
            BlockHitResult hit = new BlockHitResult(
                    Vec3d.ofCenter(support).add(0.0, 0.5, 0.0), Direction.UP, support, false);
            client.interactionManager.interactBlock(player, Hand.MAIN_HAND, hit);
            player.swingHand(Hand.MAIN_HAND);
            delay = 2;
            return;
        }
    }
}
