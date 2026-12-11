package dev.gdslash.cinematiccredits.client;

import dev.gdslash.cinematiccredits.CinematicCredits;
import dev.gdslash.cinematiccredits.CinematicCreditsConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.nio.file.Files;

public final class CinematicScreen extends Screen {
    private CinematicMediaPlayer player;
    private boolean mediaUnavailable;

    public CinematicScreen() {
        super(Text.literal("Cinematic Credits"));
    }

    @Override
    protected void init() {
        super.init();
        CinematicCreditsConfig.ensureMediaDirectory();
        if (!Files.isRegularFile(CinematicCreditsConfig.VIDEO)
                || !Files.isRegularFile(CinematicCreditsConfig.MUSIC)) {
            mediaUnavailable = true;
            return;
        }
        try {
            player = new CinematicMediaPlayer(CinematicCreditsConfig.VIDEO, CinematicCreditsConfig.MUSIC);
            player.start();
        } catch (Exception exception) {
            mediaUnavailable = true;
            CinematicCredits.LOGGER.error("Unable to start credits cinematic", exception);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (player != null && player.isFinished()) {
            close();
        }
    }

    @Override
    public void close() {
        if (player != null) {
            player.close();
            player = null;
        }
        // Return to the title screen after playback or when skipped.
        if (client != null) {
            client.setScreen(null);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) { // Escape
            close();
            return true;
        }
        return true; // Keep the cinematic free of vanilla UI interactions.
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xFF000000);
        if (player != null) {
            player.render(context, width, height);
        } else if (mediaUnavailable) {
            context.drawCenteredTextWithShadow(textRenderer,
                    Text.literal("Add cinematic.mp4 and soundtrack.wav to config/cinematic-credits"),
                    width / 2, height / 2, 0xFFFFFFFF);
        }
    }
}
