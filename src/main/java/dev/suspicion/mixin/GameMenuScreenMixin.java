package dev.suspicion.mixin;

import dev.suspicion.config.Style;
import dev.suspicion.util.PauseButton;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameMenuScreen.class)
public class GameMenuScreenMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void suspicion$renderButton(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Screen self = (Screen) (Object) this;
        int[] bounds = PauseButton.bounds(self);
        if (bounds == null) {
            return;
        }
        int x = bounds[0];
        int y = bounds[1];
        int width = bounds[2];
        int height = bounds[3];

        boolean hovered = mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
        context.fill(x, y, x + width, y + height, hovered ? 0xFF1C1C1C : 0xFF0D0D0D);
        int borderColor = hovered ? Style.accent() : Style.translucentAccent(0x99);
        context.fill(x, y, x + width, y + 1, borderColor);
        context.fill(x, y + height - 1, x + width, y + height, borderColor);
        context.fill(x, y, x + 1, y + height, borderColor);
        context.fill(x + width - 1, y, x + width, y + height, borderColor);

        String label = "Suspicion Settings";
        MinecraftClient client = MinecraftClient.getInstance();
        context.drawTextWithShadow(client.textRenderer, label,
                x + (width - client.textRenderer.getWidth(label)) / 2,
                y + (height - 8) / 2, hovered ? 0xFFFFFFFF : Style.accent());
    }
}
