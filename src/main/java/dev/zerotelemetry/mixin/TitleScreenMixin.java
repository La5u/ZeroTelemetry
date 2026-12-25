package dev.zerotelemetry.mixin;

import dev.zerotelemetry.ZeroTelemetryConfig;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.FriendsButton;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Shadow
    private int getHorizontalPosition(int index, int total, int width) {
        throw new AssertionError();
    }

    @Inject(method = "realmsNotificationsEnabled", at = @At("HEAD"), cancellable = true)
    private void zt$disableRealmsNotifications(CallbackInfoReturnable<Boolean> cir) {
        if (ZeroTelemetryConfig.get().blockRealms) {
            cir.setReturnValue(false);
        }
    }

    @Redirect(
        method = "createNormalMenuOptions",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/TitleScreen;addRenderableWidget(Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;"
        )
    )
    private <T extends GuiEventListener & Renderable & NarratableEntry> T zt$skipRealmsButton(
        TitleScreen self,
        T widget
    ) {
        if (ZeroTelemetryConfig.get().blockRealms
            && widget instanceof Button button
            && button.getMessage().equals(Component.translatable("menu.online"))) {
            return widget;
        }
        return super.addRenderableWidget(widget);
    }

    @Inject(method = "createNormalMenuOptions", at = @At("RETURN"), cancellable = true)
    private void zt$compactMenuY(int y, int spacing, CallbackInfoReturnable<Integer> cir) {
        if (ZeroTelemetryConfig.get().blockRealms) {
            cir.setReturnValue(cir.getReturnValueI() - spacing);
        }
    }

    @Redirect(
        method = "init",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/TitleScreen;addRenderableWidget(Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;"
        )
    )
    private <T extends GuiEventListener & Renderable & NarratableEntry> T zt$skipFriendsButton(
        TitleScreen self,
        T widget
    ) {
        if (ZeroTelemetryConfig.get().blockFriendsAndPresence && widget instanceof FriendsButton) {
            return widget;
        }
        return super.addRenderableWidget(widget);
    }

    @Redirect(
        method = "init",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/TitleScreen;getHorizontalPosition(III)I"
        )
    )
    private int zt$recenterIconButtons(TitleScreen self, int index, int total, int width) {
        if (ZeroTelemetryConfig.get().blockFriendsAndPresence) {
            return this.getHorizontalPosition(Math.max(1, index - 1), Math.max(1, total - 1), width);
        }
        return this.getHorizontalPosition(index, total, width);
    }
}
