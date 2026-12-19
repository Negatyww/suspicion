package dev.suspicion.mixin;

import dev.suspicion.module.ModuleManager;
import dev.suspicion.module.player.FastPlace;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    private static final String VANILLA_TITLE = "Minecraft";
    private static final String CLIENT_TITLE = "Suspicion Client";

    @Shadow
    private int itemUseCooldown;

    @Inject(method = "getWindowTitle", at = @At("RETURN"), cancellable = true)
    private void suspicion$windowTitle(CallbackInfoReturnable<String> cir) {
        String title = cir.getReturnValue();
        if (title == null || !title.startsWith(VANILLA_TITLE)) {
            return;
        }
        cir.setReturnValue(CLIENT_TITLE + title.substring(VANILLA_TITLE.length()));
    }

    @Inject(method = "doItemUse", at = @At("HEAD"))
    private void suspicion$fastPlace(CallbackInfo ci) {
        FastPlace fastPlace = ModuleManager.INSTANCE.get(FastPlace.class);
        if (fastPlace != null && fastPlace.isEnabled()) {
            this.itemUseCooldown = 0;
        }
    }
}
