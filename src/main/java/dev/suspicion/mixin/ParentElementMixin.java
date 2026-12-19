package dev.suspicion.mixin;

import dev.suspicion.gui.SuspicionScreen;
import dev.suspicion.util.PauseButton;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.ParentElement;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParentElement.class)
public interface ParentElementMixin {
    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void suspicion$pauseButton(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (!((Object) this instanceof GameMenuScreen) || button != 0) {
            return;
        }
        int[] bounds = PauseButton.bounds((Screen) (Object) this);
        if (bounds == null) {
            return;
        }
        if (mouseX >= bounds[0] && mouseX < bounds[0] + bounds[2]
                && mouseY >= bounds[1] && mouseY < bounds[1] + bounds[3]) {
            MinecraftClient.getInstance().setScreen(new SuspicionScreen());
            cir.setReturnValue(true);
        }
    }
}
