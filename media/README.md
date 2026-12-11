# Bundled media

Cinematic Credits now loads its media directly from resources packaged inside the mod JAR:

- `src/main/resources/assets/cinematic_credits/media/cinematic.mp4`
- `src/main/resources/assets/cinematic_credits/media/soundtrack.wav`

The current files are intentionally empty placeholders. Replace them with your video and soundtrack, commit the files, and rebuild the mod. The media is extracted to a temporary directory at runtime for FFmpeg and Java Sound; no manual copy into `.minecraft/config` is needed.

Use media you have permission to distribute. Keep in mind that large video files can make the repository and mod JAR very large; Git LFS may be appropriate for a substantial final video.
