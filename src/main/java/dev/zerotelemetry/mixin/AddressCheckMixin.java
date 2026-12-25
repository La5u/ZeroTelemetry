package dev.zerotelemetry.mixin;

import dev.zerotelemetry.ZeroTelemetryConfig;
import dev.zerotelemetry.ZeroTelemetryStubs;
import net.minecraft.client.multiplayer.resolver.AddressCheck;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AddressCheck.class)
public interface AddressCheckMixin {
    @Inject(method = "createFromService", at = @At("HEAD"), cancellable = true)
    private static void zt$skipBlockedServersFetch(CallbackInfoReturnable<AddressCheck> cir) {
        if (ZeroTelemetryConfig.get().blockMojangServerBlocklist) {
            cir.setReturnValue(ZeroTelemetryStubs.ALLOW_ALL);
        }
    }
}
