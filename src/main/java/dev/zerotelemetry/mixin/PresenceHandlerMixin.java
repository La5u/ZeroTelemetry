package dev.zerotelemetry.mixin;

import dev.zerotelemetry.ZeroTelemetryConfig;
import net.minecraft.client.gui.screens.social.PresenceHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PresenceHandler.class)
public abstract class PresenceHandlerMixin {
    @Inject(method = "isPresenceSharingDisabled", at = @At("HEAD"), cancellable = true)
    private void zt$disablePresenceSharing(CallbackInfoReturnable<Boolean> cir) {
        if (ZeroTelemetryConfig.get().blockFriendsAndPresence) {
            cir.setReturnValue(true);
        }
    }
}
