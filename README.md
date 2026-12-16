# NTM Void Addon

<img src="src/main/resources/assets/ntmvoid/icon.png" width="112" alt="Void Addon black hole icon" align="right">

Stuff I think would look good in NTM.

**Minecraft 1.12.2 · Cleanroom · Java 25 · Alpha 0.0.9**

Void Addon is an independent community project by [Voidhole404](https://github.com/Voidhole404). Its in-game mod ID is `ntmvoid`.

## Installation

1. Set up Minecraft 1.12.2 with Cleanroom and Java 25. The development profile uses Cleanroom 0.7.14-alpha and [NTM Community Edition](https://github.com/Warfactory-Official/Hbm-s-Nuclear-Tech-CE) 2.6.1.0.
2. Install NTM CE and its dependencies. The addon uses the MixinBooter API.
3. Place the release file `Void-Addon-0.0.9.jar` in the instance’s `mods` directory. Keep only one version installed.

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

Use JDK 25 and the included Gradle 9.2.1 wrapper. You need development JARs with deobfuscated names for both NTM CE and Cursed. Cursed is optional at runtime but required for compilation. Space is not a build dependency for now.

Replace the two example paths with your development JARs. Run this command in PowerShell from the project root to build without installing into a launcher profile.

```powershell
.\gradlew.bat clean assemble check reobfJar "-PhbmDevJar=C:/mod-dev/hbm-dev.jar" "-PleafiaDevJar=C:/mod-dev/leafia-dev.jar"
```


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
