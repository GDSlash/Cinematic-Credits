package dev.gdslash.cinematiccredits.mixin;

import dev.gdslash.cinematiccredits.client.CinematicScreen;
import net.minecraft.client.gui.screen.CreditsScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreditsScreen.class)
public abstract class CreditsScreenMixin extends Screen {
    protected CreditsScreenMixin() {
        super(null);
    }

    @Inject(method = "init", at = @At("HEAD"), cancellable = true)
    private void cinematicCredits$replaceVanillaCredits(CallbackInfo ci) {
        MinecraftClient.getInstance().setScreen(new CinematicScreen());
        ci.cancel();
    }
}
