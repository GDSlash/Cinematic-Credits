# Cinematic Credits

A client-side Fabric mod for Minecraft Java **1.21.11**. The goal is to replace the vanilla End credits with a full-screen cinematic, synchronized soundtrack, and a clean return to the title screen.

> **Status: initial implementation scaffold.** The project structure and playback adapter are in place, but the Minecraft texture upload/render bridge and a verified Gradle build still need to be completed. Do not treat this commit as a release-ready JAR.

## Media files

The mod reads media from your Minecraft config folder:

```
.minecraft/
└── config/
    └── cinematic-credits/
        ├── cinematic.mp4
        └── soundtrack.wav
```

- `cinematic.mp4`: your cinematic video.
- `soundtrack.wav`: your soundtrack as a WAV file.

Media is not bundled in this repository. Only add media you have permission to use.

## Intended controls

- **Esc** — skip the cinematic.
- No HUD or vanilla credits UI during playback.
- Return to the title screen when playback ends.

## Build

Requires JDK 21 and Gradle (the wrapper will be added with the first verified build).

```bash
gradle build
```

The output JAR will be in `build/libs/`.

## Compatibility

- Minecraft Java 1.21.11
- Fabric Loader
- Client-side only

## License

MIT. See [LICENSE](LICENSE).
