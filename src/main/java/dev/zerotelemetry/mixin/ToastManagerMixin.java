package dev.zerotelemetry.mixin;

import dev.zerotelemetry.ZeroTelemetryConfig;
import net.minecraft.client.gui.components.toasts.RecipeToast;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.gui.components.toasts.TutorialToast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ToastManager.class)
public abstract class ToastManagerMixin {
    @Inject(method = "addToast", at = @At("HEAD"), cancellable = true)
    private void zt$filterToasts(Toast toast, CallbackInfo ci) {
        if (!ZeroTelemetryConfig.get().hideBloatToasts) {
            return;
        }
        if (toast instanceof TutorialToast || toast instanceof RecipeToast) {
            ci.cancel();
            return;
        }
        if (toast instanceof SystemToast systemToast) {
            SystemToast.SystemToastId id = systemToast.getToken();
            if (id == SystemToast.SystemToastId.UNSECURE_SERVER_WARNING
                || id == SystemToast.SystemToastId.FRIEND_SYSTEM_NOTIFICATION) {
                ci.cancel();
            }
        }
    }
}
