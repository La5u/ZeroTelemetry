package dev.zerotelemetry.mixin;

import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.services.FriendsService;
import com.mojang.authlib.services.MinecraftServicesDiscoveryService;
import dev.zerotelemetry.ZeroTelemetryConfig;
import dev.zerotelemetry.ZeroTelemetryStubs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.main.GameConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "allowsTelemetry", at = @At("HEAD"), cancellable = true)
    private void zt$disableTelemetry(CallbackInfoReturnable<Boolean> cir) {
        if (ZeroTelemetryConfig.get().blockTelemetry) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "extraTelemetryAvailable", at = @At("HEAD"), cancellable = true)
    private void zt$disableExtraTelemetryAvailable(CallbackInfoReturnable<Boolean> cir) {
        if (ZeroTelemetryConfig.get().blockTelemetry) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "telemetryOptInExtra", at = @At("HEAD"), cancellable = true)
    private void zt$disableTelemetryOptInExtra(CallbackInfoReturnable<Boolean> cir) {
        if (ZeroTelemetryConfig.get().blockTelemetry) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "toggleFriendsScreen", at = @At("HEAD"), cancellable = true)
    private void zt$disableFriendsHotkey(CallbackInfoReturnable<Boolean> cir) {
        if (ZeroTelemetryConfig.get().blockFriendsAndPresence) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "createUserApiService", at = @At("HEAD"), cancellable = true)
    private static void zt$silentUserApiFastPath(
        MinecraftServicesDiscoveryService discoveryService,
        GameConfig gameConfig,
        CallbackInfoReturnable<UserApiService> cir
    ) {
        ZeroTelemetryConfig cfg = ZeroTelemetryConfig.get();
        if (cfg.blockTelemetry && cfg.blockChatReporting && cfg.blockChatSigningKeyPair) {
            cir.setReturnValue(ZeroTelemetryStubs.createSilentUserApi(cfg));
        }
    }

    @Inject(method = "createUserApiService", at = @At("RETURN"), cancellable = true)
    private static void zt$wrapUserApi(
        MinecraftServicesDiscoveryService discoveryService,
        GameConfig gameConfig,
        CallbackInfoReturnable<UserApiService> cir
    ) {
        ZeroTelemetryConfig cfg = ZeroTelemetryConfig.get();
        if (cfg.blockTelemetry && cfg.blockChatReporting && cfg.blockChatSigningKeyPair) {
            return;
        }
        UserApiService ret = cir.getReturnValue();
        if (ret != null) {
            cir.setReturnValue(ZeroTelemetryStubs.wrapUserApiService(ret));
        }
    }

    @Redirect(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/authlib/services/MinecraftServicesDiscoveryService;createFriendsService(Ljava/lang/String;)Lcom/mojang/authlib/services/FriendsService;"
        )
    )
    private FriendsService zt$silentFriendsService(
        MinecraftServicesDiscoveryService discoveryService,
        String accessToken
    ) {
        if (ZeroTelemetryConfig.get().blockFriendsAndPresence) {
            return ZeroTelemetryStubs.SILENT_FRIENDS_SERVICE;
        }
        return discoveryService.createFriendsService(accessToken);
    }
}
