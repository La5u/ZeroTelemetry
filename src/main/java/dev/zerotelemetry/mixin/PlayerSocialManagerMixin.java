package dev.zerotelemetry.mixin;

import dev.zerotelemetry.ZeroTelemetryConfig;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerSocialManager.class)
public abstract class PlayerSocialManagerMixin {
    @Inject(method = "isFriendListEnabled", at = @At("HEAD"), cancellable = true)
    private void zt$disableFriends(CallbackInfoReturnable<Boolean> cir) {
        if (ZeroTelemetryConfig.get().blockFriendsAndPresence) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "isAllowFriendRequests", at = @At("HEAD"), cancellable = true)
    private void zt$disableFriendRequests(CallbackInfoReturnable<Boolean> cir) {
        if (ZeroTelemetryConfig.get().blockFriendsAndPresence) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "setFriendListEnabled", at = @At("HEAD"), cancellable = true)
    private void zt$blockEnablingFriends(boolean enabled, CallbackInfo ci) {
        if (enabled && ZeroTelemetryConfig.get().blockFriendsAndPresence) {
            ci.cancel();
        }
    }
}
