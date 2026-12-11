package dev.gdslash.cinematiccredits.client;

import dev.gdslash.cinematiccredits.CinematicCredits;
import dev.gdslash.cinematiccredits.CinematicCreditsConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

import java.nio.file.Files;
import java.nio.file.Path;

public final class CinematicScreen extends Screen {
    private CinematicMediaPlayer player;
    private boolean mediaUnavailable;

    public CinematicScreen() {
        super(Text.literal("Cinematic Credits"));
    }

    @Override
    protected void init() {
        super.init();
        try {
            Path[] media = CinematicCreditsConfig.extractBundledMedia();
            if (Files.size(media[0]) == 0 || Files.size(media[1]) == 0) {
                mediaUnavailable = true;
                return;
            }
            player = new CinematicMediaPlayer(media[0], media[1]);
            player.start();
        } catch (Exception exception) {
            mediaUnavailable = true;
            CinematicCredits.LOGGER.error("Unable to load bundled credits media", exception);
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
        if (client != null) {
            client.setScreen(new TitleScreen());
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == 256) {
            close();
            return true;
        }
        return true;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xFF000000);
        if (player != null) {
            player.render(context, width, height);
        } else if (mediaUnavailable) {
            context.drawCenteredTextWithShadow(textRenderer,
                    Text.literal("Bundled media placeholders are empty. Replace media/cinematic.mp4 and media/soundtrack.wav in the mod source, then rebuild."),
                    width / 2, height / 2, 0xFFFFFFFF);
        }
    }
}
