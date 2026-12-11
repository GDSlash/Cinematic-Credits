package dev.gdslash.cinematiccredits;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;

public final class CinematicCreditsClient implements ClientModInitializer {
    public static final String MOD_ID = "cinematic_credits";

    @Override
    public void onInitializeClient() {
        // The mixin swaps the vanilla End credits screen for our cinematic screen.
        // Media is intentionally user-supplied and is never bundled in the mod jar.
        CinematicCreditsConfig.ensureMediaDirectory();
    }

    public static MinecraftClient client() {
        return MinecraftClient.getInstance();
    }
}
