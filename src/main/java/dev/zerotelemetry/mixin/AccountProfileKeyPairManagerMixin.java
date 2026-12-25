package dev.zerotelemetry.mixin;

import dev.zerotelemetry.ZeroTelemetryConfig;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.multiplayer.AccountProfileKeyPairManager;
import net.minecraft.world.entity.player.ProfileKeyPair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AccountProfileKeyPairManager.class)
public abstract class AccountProfileKeyPairManagerMixin {
    @Inject(method = "prepareKeyPair", at = @At("HEAD"), cancellable = true)
    private void zt$skipKeyPairFetch(CallbackInfoReturnable<CompletableFuture<Optional<ProfileKeyPair>>> cir) {
        if (ZeroTelemetryConfig.get().blockChatSigningKeyPair) {
            cir.setReturnValue(CompletableFuture.completedFuture(Optional.empty()));
        }
    }

    @Inject(method = "shouldRefreshKeyPair", at = @At("HEAD"), cancellable = true)
    private void zt$neverRefreshKeyPair(CallbackInfoReturnable<Boolean> cir) {
        if (ZeroTelemetryConfig.get().blockChatSigningKeyPair) {
            cir.setReturnValue(false);
        }
    }
}
