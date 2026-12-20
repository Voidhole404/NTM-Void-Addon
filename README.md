# NTM Void Addon

[![Download on CurseForge](https://img.shields.io/badge/Download%20on-CurseForge-F16436?style=for-the-badge&logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/ntm-void-addon)

<img src="src/main/resources/assets/ntmvoid/icon.png" width="112" alt="Void Addon black hole icon" align="right">

**NTM Void Addon** is a community addon for [HBM’s Nuclear Tech Mod Community Edition](https://github.com/Warfactory-Official/Hbm-s-Nuclear-Tech-CE) on Minecraft 1.12.2, created by [Voidhole404](https://github.com/Voidhole404).

Build industrial machines, automate resource production and experiment with artificial sunlight. The addon also adds construction materials and equipment, expands existing machine recipes and adjusts the balance of selected NTM items.

## Installation

1. Choose Forge with Java 8 and MixinBooter, or Cleanroom with Java 25 and its built-in Mixin support.
2. Install NTM Community Edition and its dependencies. Check the [CurseForge files page](https://www.curseforge.com/minecraft/mc-mods/ntm-void-addon/files) for compatible builds.
3. Download the Void Addon release JAR and place it in your instance’s `mods` folder. Remove any older copy of the addon. For multiplayer, use the same build on the client and server.

[NTM Cursed Addon](https://github.com/ntmleafia/NTM-Cursed-Addon) is optional and enables additional balance changes. [NTM CE Space](https://github.com/Warfactory-Official/Hbm-s-Nuclear-Tech-CE-Space) is also optional. Space integration is planned for a future update.

## Building on Windows

Set `JAVA_HOME` to JDK 25 and run the Gradle wrapper from the project root in PowerShell.

```powershell
.\gradlew.bat assemble check reobfJar
```

Gradle downloads the dependencies specified in [build.gradle](build.gradle) and prepares the development mappings for NTM CE and Cursed. The first build requires internet access. For local forks, use `-PhbmDevJar=...` or `-PleafiaDevJar=...` to point to a deobfuscated development JAR.

The release JAR in `build/libs/` works with both loaders. The `-dev.jar` is for development only. The `check` task verifies Java 8 bytecode compatibility.

## Credits

| Project | Authors and contributors |
| --- | --- |
| [HBM’s Nuclear Tech Mod · 1.7.10](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT) | HBMMods (The Bobcat), original creator, and the NTM contributors |
| [NTM Space · 1.7.10](https://github.com/JameH2/Hbm-s-Nuclear-Tech-GIT/tree/space-travel-twopointfive) | JameH2 and Mellow, developers of the space travel fork |
| [NTM Community Edition · 1.12.2](https://github.com/Warfactory-Official/Hbm-s-Nuclear-Tech-CE) | MrNorwood, TheSlize, Movblock, EOS, Alcater, Drillgon200 and HBMMods (The Bobcat) |
| [NTM CE Space Addon · 1.12.2](https://github.com/Warfactory-Official/Hbm-s-Nuclear-Tech-CE-Space) | Th3_Sl1ze, Movblock, Mellow, JameH2 and HBMMods (The Bobcat) |
| [NTM Cursed Addon · 1.12.2](https://github.com/ntmleafia/NTM-Cursed-Addon) | Leafia and movblock |

The CE and Space author lists follow their respective mod metadata. Thanks to everyone who contributed code, models, textures, translations and testing across these projects.

AI tools assisted with Void Addon code, assets and documentation.

## Licensing

Original Void Addon code by Voidhole404 is licensed under [GPL-3.0-only](LICENSE).
