package dev.zerotelemetry.mixin;

import dev.zerotelemetry.ZeroTelemetryConfig;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {
    @Inject(method = "addSocialInteractionsToast", at = @At("HEAD"), cancellable = true)
    private void zt$skipSocialToast(CallbackInfo ci) {
        if (ZeroTelemetryConfig.get().hideBloatToasts) {
            ci.cancel();
        }
    }
}
