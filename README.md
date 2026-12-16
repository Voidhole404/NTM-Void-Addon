# NTM Void Addon

<img src="src/main/resources/assets/ntmvoid/icon.png" width="112" alt="Void Addon black hole icon" align="right">

Automate glyphid egg production, turn cobblestone into dirt and adjust industrial power storage in HBM’s Nuclear Tech Mod Community Edition.

**Minecraft 1.12.2 · Cleanroom · Java 25 · Alpha 0.0.9**

Void Addon is an independent community project by [Voidhole404](https://github.com/Voidhole404). Its in-game mod ID is `ntmvoid`.

## Installation

1. Set up Minecraft 1.12.2 with Cleanroom and Java 25. The development profile uses Cleanroom 0.7.14-alpha and [NTM Community Edition](https://github.com/Warfactory-Official/Hbm-s-Nuclear-Tech-CE) 2.6.1.0.
2. Install NTM CE and its dependencies. The addon uses the MixinBooter API.
3. Place the release file `Void-Addon-0.0.9.jar` in the instance’s `mods` directory. Keep only one version installed.

[NTM Cursed Addon](https://github.com/ntmleafia/NTM-Cursed-Addon) enables the turbine changes. [NTM CE Space](https://github.com/Warfactory-Official/Hbm-s-Nuclear-Tech-CE-Space) is optional. The local profile includes Space 0.9.2. Dedicated-server testing is pending.

> [!WARNING]
> Back up worlds that used the old `voidaddon` namespace. There is no automatic migration to `ntmvoid`. Blocks and items with old IDs may disappear.

## Machines and items

### Mechanized Glyphid Hive

Build the 3 × 3 × 2 hive in the Assembly Machine or Assembly Factory. Each of its nine ports accepts water and HE and can export eggs. You can also collect eggs through the GUI. The hive hums while it runs.

| Per production cycle | Amount |
| --- | --- |
| Time | 10 seconds at 20 TPS |
| Water | 1,000 mB |
| Energy | 2,500 HE |
| Glyphid eggs | 2 with an 80% chance, 3 with a 20% chance |

The hive stores 10,000 mB of water and 50,000 HE. It pauses when supplies run low or the output slot lacks room for three eggs.

### Rock Mill

The dry recipe consumes one cobblestone over 5 seconds at 20 TPS and draws 25 HE per tick. Two independent rolls each yield two dirt blocks, with chances of 50% and 25%. A cycle can produce zero, two or four blocks.

### Filtered Cigarette

Combine tobacco, paper and a charcoal filter. Hold the use button for 1.5 seconds to light it. It lasts 3 minutes 30 seconds at 20 TPS and stays visible when you switch slots. Press **H** to discard it early or change the binding in Controls. In Survival, lighting one adds 144 Black Lung points.

The first-person model follows local lighting and the View Bobbing setting. The ember stays bright in darkness.

## Balance changes

- Meteorite swords and the Crucible have revised damage values.
- The schrabidium battery stores 12.5 billion HE. The Desh battery stores 2.5 billion HE when available.
- With Cursed installed, the Medium Wind Turbine uses four Welded Steel Plates in place of four High-Speed Steel Pipes. Turbines can stand next to each other and check for obstructions every 600–800 ticks.

## Building on Windows

Use JDK 25 and the included Gradle 9.2.1 wrapper. You need development JARs with deobfuscated names for both NTM CE and Cursed. Cursed is optional at runtime but required for compilation. Space is not a build dependency.

The local build uses the CE 2.6.1.0 vh10 dev JAR and the Cursed vh5 Java 25 dev JAR. These local fork builds are not bundled. Building with stock upstream artifacts remains unverified.

Replace the two example paths with your development JARs. Run this command in PowerShell from the project root to build without installing into a launcher profile.

```powershell
.\gradlew.bat clean assemble check reobfJar "-PhbmDevJar=C:/mod-dev/hbm-dev.jar" "-PleafiaDevJar=C:/mod-dev/leafia-dev.jar"
```

The release JAR goes to `build/libs`. With an existing Gradle dependency cache and a cached decompiled Minecraft JAR, add `--offline -x downloadFernflower`. The separate `build` task also deploys to the marked local Prism test instance if present.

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

Original Void Addon code by Voidhole404 is licensed under the [GNU General Public License, version 3 only](LICENSE) (GPL-3.0-only). Third-party components retain their own licenses. See [NOTICE](NOTICE) for scope and upstream credits.
