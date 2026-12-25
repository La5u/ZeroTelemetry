package dev.zerotelemetry.mixin;

import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.client.Request;
import com.mojang.realmsclient.dto.PingResult;
import dev.zerotelemetry.ZeroTelemetryConfig;
import java.util.Set;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RealmsClient.class)
public abstract class RealmsClientMixin {
    @Inject(method = "fetchFeatureFlags", at = @At("HEAD"), cancellable = true)
    private void zt$skipFeatureFlags(CallbackInfoReturnable<Set<String>> cir) {
        if (ZeroTelemetryConfig.get().blockRealms) {
            cir.setReturnValue(Set.of());
        }
    }

    @Inject(method = "sendPingResults", at = @At("HEAD"), cancellable = true)
    private void zt$skipPingResults(PingResult result, CallbackInfo ci) {
        if (ZeroTelemetryConfig.get().blockRealms) {
            ci.cancel();
        }
    }

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private void zt$blockAllRealmsHttp(Request<?> request, CallbackInfoReturnable<String> cir) {
        if (ZeroTelemetryConfig.get().blockRealms) {
            cir.setReturnValue("");
        }
    }
}
