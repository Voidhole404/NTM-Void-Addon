# NTM Void Addon

[![Download on CurseForge](https://img.shields.io/badge/Download%20on-CurseForge-F16436?style=for-the-badge&logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/ntm-void-addon)

<img src="src/main/resources/assets/ntmvoid/icon.png" width="112" alt="Void Addon black hole icon" align="right">

Stuff I think would look good in NTM.

**Minecraft 1.12.2 · Forge + Java 8 or Cleanroom + Java 25 · Alpha 0.0.10**

Void Addon is an independent community project by [Voidhole404](https://github.com/Voidhole404). Its in-game mod ID is `ntmvoid`.

## Installation

Use the same `Void-Addon-0.0.10.jar` for both setups.

1. Choose Forge 1.12.2 with Java 8 and MixinBooter, or Cleanroom with Java 25 and its built-in MixinBooter support.
2. Install [NTM Community Edition](https://github.com/Warfactory-Official/Hbm-s-Nuclear-Tech-CE) 2.6.1.0 and its dependencies. Use Java 8-compatible builds of all mods on Forge.
3. Put the release JAR in the instance’s `mods` directory. Keep only one version installed.

The Forge 14.23.5.2864 and Cleanroom 0.7.14-alpha mod discovery parsers read the same JAR successfully. Full in-game testing of this version is pending.

[NTM Cursed Addon](https://github.com/ntmleafia/NTM-Cursed-Addon) enables the turbine changes. [NTM CE Space](https://github.com/Warfactory-Official/Hbm-s-Nuclear-Tech-CE-Space) is optional. Changes for the Space Addon are planned for a future update. The local profile includes Space 0.9.2. Dedicated-server testing is pending.


## Machines and items

- Mechanized Glyphid Hive
- Rock Mill
- Filtered Cigarette

## Balance changes

- Meteorite swords and the Crucible have revised damage values.
- The schrabidium battery stores 12.5 billion HE. The Desh battery stores 2.5 billion HE when available.
- With Cursed installed, the Medium Wind Turbine uses four Welded Steel Plates in place of four High-Speed Steel Pipes. Turbines can stand next to each other and check for obstructions every 600–800 ticks.

## Building on Windows

Set JAVA_HOME to JDK 25. From the project root, run this command in PowerShell.

```powershell
.\gradlew.bat assemble check
```

Gradle downloads [NTM CE 2.6.1.0](https://modrinth.com/mod/ntm-ce/version/8te6YIHl) and [Cursed v56_feature](https://github.com/ntmleafia/NTM-Cursed-Addon/releases/tag/v56_feature) and prepares their development mappings automatically. The first build needs internet access. Cursed is optional in game. Space is not required to build.

Use `build/libs/Void-Addon-0.0.10.jar` for both loaders. The `-dev.jar` is for development only. The compiler targets Java 8, and the check task verifies the release bytecode.

For local forks, override either dependency with `-PhbmDevJar=...` or `-PleafiaDevJar=...` pointing to a deobfuscated JAR.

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

Original Void Addon code by Voidhole404 is licensed under the (GPL-3.0-only).
