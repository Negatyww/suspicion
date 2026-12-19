package dev.suspicion.mixin;

import dev.suspicion.module.world.CaveFinder;
import dev.suspicion.module.world.XRay;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractBlock.AbstractBlockState.class)
public abstract class BlockStateMixin {
    @Inject(method = "getRenderType", at = @At("HEAD"), cancellable = true)
    private void suspicion$xray(CallbackInfoReturnable<BlockRenderType> cir) {
        boolean xray = XRay.active();
        boolean caveFinder = CaveFinder.active();
        if (!xray && !caveFinder) {
            return;
        }
        BlockState state = (BlockState) (Object) this;
        boolean visible = xray ? XRay.isVisible(state) : CaveFinder.isVisible(state);
        if (!visible) {
            cir.setReturnValue(BlockRenderType.INVISIBLE);
        }
    }
}
