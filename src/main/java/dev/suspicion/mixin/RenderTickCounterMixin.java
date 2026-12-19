package dev.suspicion.mixin;

import dev.suspicion.module.ModuleManager;
import dev.suspicion.module.movement.Timer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderTickCounter.class)
public class RenderTickCounterMixin {
    @Inject(method = "beginRenderTick", at = @At("RETURN"), cancellable = true)
    private void suspicion$timer(CallbackInfoReturnable<Integer> cir) {
        Timer timer = ModuleManager.INSTANCE.get(Timer.class);
        if (timer == null || !timer.isEnabled()) {
            return;
        }
        int ticks = cir.getReturnValue();
        if (ticks <= 0) {
            return;
        }
        cir.setReturnValue((int) Math.round(ticks * timer.speed()));
    }
}
