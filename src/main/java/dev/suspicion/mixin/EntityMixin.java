package dev.suspicion.mixin;

import dev.suspicion.module.ModuleManager;
import dev.suspicion.module.combat.AntiKnockback;
import dev.suspicion.module.combat.Velocity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "setVelocityClient", at = @At("HEAD"), cancellable = true)
    private void suspicion$modifyKnockback(double x, double y, double z, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (self != MinecraftClient.getInstance().player) {
            return;
        }

        AntiKnockback antiKnockback = ModuleManager.INSTANCE.get(AntiKnockback.class);
        if (antiKnockback != null && antiKnockback.isEnabled()) {
            ci.cancel();
            return;
        }

        Velocity velocity = ModuleManager.INSTANCE.get(Velocity.class);
        if (velocity != null && velocity.isEnabled()) {
            double factor = velocity.factor();
            self.setVelocity(x * factor, y * factor, z * factor);
            ci.cancel();
        }
    }
}
