package dev.zerotelemetry.mixin;

import com.mojang.realmsclient.RealmsAvailability;
import dev.zerotelemetry.ZeroTelemetryConfig;
import java.util.concurrent.CompletableFuture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RealmsAvailability.class)
public abstract class RealmsAvailabilityMixin {
    @Inject(method = "get", at = @At("HEAD"), cancellable = true)
    private static void zt$skipRealmsCheck(CallbackInfoReturnable<CompletableFuture<RealmsAvailability.Result>> cir) {
        if (ZeroTelemetryConfig.get().blockRealms) {
            cir.setReturnValue(
                CompletableFuture.completedFuture(new RealmsAvailability.Result(RealmsAvailability.Type.AUTHENTICATION_ERROR))
            );
        }
    }
}
