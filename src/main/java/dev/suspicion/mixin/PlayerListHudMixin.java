package dev.suspicion.mixin;

import dev.suspicion.module.client.NickProtect;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerListHud.class)
public class PlayerListHudMixin {
    @Inject(method = "getPlayerName", at = @At("RETURN"), cancellable = true)
    private void suspicion$nickProtect(PlayerListEntry entry, CallbackInfoReturnable<Text> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        if (!entry.getProfile().getName().equals(client.player.getGameProfile().getName())) {
            return;
        }
        String original = cir.getReturnValue().getString();
        String replaced = NickProtect.apply(original);
        if (!replaced.equals(original)) {
            cir.setReturnValue(Text.literal(replaced));
        }
    }
}
