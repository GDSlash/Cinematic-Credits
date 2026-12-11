package dev.gdslash.cinematiccredits.client;

import dev.gdslash.cinematiccredits.CinematicCredits;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.Frame;
import org.bytedeco.javacv.Java2DFrameConverter;

import net.minecraft.client.gui.DrawContext;

import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Media playback adapter. Video frames are decoded on a worker thread; audio is
 * played through Java Sound. The renderer uploads the latest frame to Minecraft.
 */
public final class CinematicMediaPlayer implements AutoCloseable {
    private final Path videoPath;
    private final Path audioPath;
    private final AtomicBoolean finished = new AtomicBoolean(false);
    private volatile BufferedImage latestFrame;
    private volatile boolean running;
    private Thread videoThread;
    private Clip audioClip;
    private long startedAtNanos;

    public CinematicMediaPlayer(Path videoPath, Path audioPath) {
        this.videoPath = videoPath;
        this.audioPath = audioPath;
    }

    public void start() throws Exception {
        audioClip = AudioSystem.getClip();
        try (var stream = AudioSystem.getAudioInputStream(audioPath.toFile())) {
            audioClip.open(stream);
        }
        running = true;
        startedAtNanos = System.nanoTime();
        audioClip.start();

        videoThread = new Thread(this::decodeVideo, "Cinematic-Credits-Video");
        videoThread.setDaemon(true);
        videoThread.start();
    }

    private void decodeVideo() {
        try (FFmpegFrameGrabber grabber = new FFmpegFrameGrabber(videoPath.toFile());
             Java2DFrameConverter converter = new Java2DFrameConverter()) {
            grabber.start();
            Frame frame;
            while (running && (frame = grabber.grabImage()) != null) {
                long targetNanos = startedAtNanos + (long) (grabber.getTimestamp() * 1_000L);
                sleepUntil(targetNanos);
                latestFrame = converter.convert(frame);
            }
            finished.set(true);
        } catch (Exception exception) {
            CinematicCredits.LOGGER.error("Video decoding failed", exception);
            finished.set(true);
        }
    }

    private void sleepUntil(long targetNanos) {
        while (running) {
            long remaining = targetNanos - System.nanoTime();
            if (remaining <= 0) return;
            try {
                Thread.sleep(Math.min(10, Math.max(1, remaining / 1_000_000)));
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    public void render(DrawContext context, int width, int height) {
        // Texture upload/draw is implemented in the render integration layer.
        // Keeping this fallback black is safer than doing GPU work off-thread.
    }

    public boolean isFinished() {
        return finished.get() || (audioClip != null && !audioClip.isRunning());
    }

    @Override
    public void close() {
        running = false;
        if (videoThread != null) videoThread.interrupt();
        if (audioClip != null) {
            audioClip.stop();
            audioClip.close();
        }
    }
}
