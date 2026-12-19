package dev.suspicion.mixin;

import dev.suspicion.module.ModuleManager;
import dev.suspicion.module.player.FastBreak;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class BreakSpeedMixin {
    @Inject(method = "getBlockBreakingSpeed", at = @At("RETURN"), cancellable = true)
    private void suspicion$fastBreak(BlockState block, CallbackInfoReturnable<Float> cir) {
        FastBreak module = ModuleManager.INSTANCE.get(FastBreak.class);
        if (module != null && module.isEnabled() && (Object) this == MinecraftClient.getInstance().player) {
            cir.setReturnValue(cir.getReturnValue() * 2.0f);
        }
    }
}
