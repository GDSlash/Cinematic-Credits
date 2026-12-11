package dev.gdslash.cinematiccredits;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class CinematicCreditsConfig {
    private static final String VIDEO_RESOURCE = "/assets/cinematic_credits/media/cinematic.mp4";
    private static final String MUSIC_RESOURCE = "/assets/cinematic_credits/media/soundtrack.wav";
    private static final Path RUNTIME_DIRECTORY =
            FabricLoader.getInstance().getConfigDir().resolve("cinematic-credits");

    private CinematicCreditsConfig() {}

    /**
     * Extracts the media bundled in the mod JAR to a temporary directory because
     * FFmpeg and Java Sound consume filesystem files. The repository resources
     * are the source of truth; users no longer need to copy files into config.
     */
    public static Path[] extractBundledMedia() throws IOException {
        Path directory = Files.createTempDirectory("cinematic-credits-");
        Path video = extract(VIDEO_RESOURCE, directory.resolve("cinematic.mp4"));
        Path music = extract(MUSIC_RESOURCE, directory.resolve("soundtrack.wav"));
        return new Path[]{video, music};
    }

    private static Path extract(String resource, Path destination) throws IOException {
        try (InputStream input = CinematicCreditsConfig.class.getResourceAsStream(resource)) {
            if (input == null) {
                throw new IOException("Missing bundled media resource: " + resource);
            }
            Files.copy(input, destination, StandardCopyOption.REPLACE_EXISTING);
        }
        return destination;
    }

    public static Path getUserMediaDirectory() {
        return RUNTIME_DIRECTORY;
    }
}
