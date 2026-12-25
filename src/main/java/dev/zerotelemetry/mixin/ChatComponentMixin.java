package dev.zerotelemetry.mixin;

import dev.zerotelemetry.ZeroTelemetryConfig;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin {
    @ModifyVariable(
        method = "addPlayerMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
        at = @At("HEAD"),
        argsOnly = true
    )
    private GuiMessageTag zt$stripUnverifiedTag(GuiMessageTag tag) {
        if (ZeroTelemetryConfig.get().blockChatReporting && tag != null && !"Chat Error".equals(tag.logTag())) {
            return null;
        }
        return tag;
    }
}
