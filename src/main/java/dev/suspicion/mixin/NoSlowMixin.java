package dev.suspicion.mixin;

import dev.suspicion.module.ModuleManager;
import dev.suspicion.module.movement.NoSlow;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ClientPlayerEntity.class)
public class NoSlowMixin {
    @ModifyConstant(method = "tickMovement", constant = @Constant(floatValue = 0.2f))
    private float suspicion$noSlow(float original) {
        NoSlow module = ModuleManager.INSTANCE.get(NoSlow.class);
        return module != null && module.isEnabled() ? 1.0f : original;
    }
}
