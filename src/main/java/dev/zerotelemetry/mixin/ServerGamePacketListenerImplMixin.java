package dev.zerotelemetry.mixin;

import dev.zerotelemetry.ZeroTelemetryConfig;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FilterMask;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
    @Shadow
    public abstract void sendDisguisedChatMessage(Component content, ChatType.Bound boundChatType);

    @Inject(method = "sendPlayerChatMessage", at = @At("HEAD"), cancellable = true)
    private void zt$stripChatSignature(
        PlayerChatMessage message,
        ChatType.Bound boundChatType,
        CallbackInfo ci
    ) {
        if (!ZeroTelemetryConfig.get().stripServerChatSignatures) {
            return;
        }
        FilterMask mask = message.filterMask();
        Component content;
        if (!mask.isEmpty()) {
            content = mask.applyWithFormatting(message.signedContent());
            if (content == null) {
                ci.cancel();
                return;
            }
        } else {
            content = message.decoratedContent();
        }
        this.sendDisguisedChatMessage(content, boundChatType);
        ci.cancel();
    }
}
