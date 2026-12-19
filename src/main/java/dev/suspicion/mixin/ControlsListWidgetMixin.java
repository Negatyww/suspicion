package dev.suspicion.mixin;

import dev.suspicion.SuspicionClient;
import dev.suspicion.module.other.SelfDestruct;
import net.minecraft.client.gui.screen.option.ControlsListWidget;
import net.minecraft.client.gui.widget.EntryListWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ControlsListWidget.class)
public class ControlsListWidgetMixin {
    @SuppressWarnings({"rawtypes", "unchecked"})
    @Inject(method = "<init>", at = @At("TAIL"))
    private void suspicion$hideMenuBind(CallbackInfo ci) {
        if (!SelfDestruct.controlsHidden) {
            return;
        }
        List entries = ((EntryListWidget) (Object) this).children();
        entries.removeIf(entry -> entry instanceof KeyBindingEntryAccessor accessor
                && accessor.getBinding() == SuspicionClient.MENU_KEY);
    }
}
