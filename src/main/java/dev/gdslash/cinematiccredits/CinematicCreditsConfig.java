package dev.gdslash.cinematiccredits;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class CinematicCreditsConfig {
    public static final Path DIRECTORY =
            FabricLoader.getInstance().getConfigDir().resolve("cinematic-credits");
    public static final Path VIDEO = DIRECTORY.resolve("cinematic.mp4");
    public static final Path MUSIC = DIRECTORY.resolve("soundtrack.wav");

    private CinematicCreditsConfig() {}

    public static void ensureMediaDirectory() {
        try {
            Files.createDirectories(DIRECTORY);
        } catch (IOException exception) {
            CinematicCredits.LOGGER.error("Could not create media directory {}", DIRECTORY, exception);
        }
    }
}
