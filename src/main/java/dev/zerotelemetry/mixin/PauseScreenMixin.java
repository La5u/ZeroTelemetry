package dev.zerotelemetry.mixin;

import dev.zerotelemetry.ZeroTelemetryConfig;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.PauseScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin {
    @Redirect(
        method = "createPauseMenu",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/layouts/LinearLayout;addChild(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;",
            ordinal = 2
        )
    )
    private <T extends LayoutElement> T zt$skipFriendsIcon(LinearLayout layout, T child) {
        if (ZeroTelemetryConfig.get().blockFriendsAndPresence) {
            return child;
        }
        return layout.addChild(child);
    }

    @Redirect(
        method = "createPauseMenu",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/layouts/LinearLayout;addChild(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;",
            ordinal = 3
        )
    )
    private <T extends LayoutElement> T zt$skipPlayerReportingIcon(LinearLayout layout, T child) {
        if (ZeroTelemetryConfig.get().blockChatReporting) {
            return child;
        }
        return layout.addChild(child);
    }
}
