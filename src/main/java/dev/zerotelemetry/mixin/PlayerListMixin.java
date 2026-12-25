package dev.zerotelemetry.mixin;

import dev.zerotelemetry.ZeroTelemetryConfig;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PlayerList.class)
public abstract class PlayerListMixin {
    @Redirect(
        method = "placeNewPlayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/MinecraftServer;enforceSecureProfile()Z"
        )
    )
    private boolean zt$hideUnverifiedChatToast(MinecraftServer server) {
        if (ZeroTelemetryConfig.get().stripServerChatSignatures) {
            return true;
        }
        return server.enforceSecureProfile();
    }
}
