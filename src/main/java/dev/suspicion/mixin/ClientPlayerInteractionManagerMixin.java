package dev.suspicion.mixin;

import dev.suspicion.module.ModuleManager;
import dev.suspicion.module.combat.Reach;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public class ClientPlayerInteractionManagerMixin {
    @Inject(method = "getReachDistance", at = @At("RETURN"), cancellable = true)
    private void suspicion$reach(CallbackInfoReturnable<Float> cir) {
        Reach reach = ModuleManager.INSTANCE.get(Reach.class);
        if (reach == null || !reach.isEnabled()) {
            return;
        }
        cir.setReturnValue((float) (cir.getReturnValue() + reach.extra()));
    }
}
