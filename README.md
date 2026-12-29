# Mob Rewind: SM

An unofficial backport of [Skarrier Mobs](https://www.curseforge.com/minecraft/mc-mods/skarrier-mobs) to Minecraft 1.7.10.

![logo](images/logo_small.png)

[![hub](images/badges/github.png)](https://github.com/AngelicIndustries/MobRewindSM/releases)
[![67](images/badges/67.png)](https://67minecraft.com/mod/mob-rewind-sm)
[![maven](images/badges/maven.png)](https://maven.angelic.industries/#/releases/industries/angelic/mobrewindsm/MobRewindSM)
![forge](images/badges/forge.png)
[![cord](images/badges/cord.png)](https://discord.gg/xAWCqGrguG)

<!-- Not published yet
[![curse](images/badges/curse.png)](https://www.curseforge.com/minecraft/mc-mods/mob-rewind-sm)
[![modrinth](images/badges/modrinth.png)](https://modrinth.com/mod/mob-rewind-sm)
-->

![Endorah at sunset](images/screenshots/endorah.png)

## Features

* Tame a [Quake](https://github.com/AngelicIndustries/MobRewindSM/blob/main/wiki/Quake.md) with cactus and ride it to stomp nearby enemies.
* Tame a [Glowin](https://github.com/AngelicIndustries/MobRewindSM/blob/main/wiki/ForestsAndSwamps.md#glowin) with glowstone dust to gain Night Vision.
* Mine the statue in a Stone Circle to wake a [Stone Golem](https://github.com/AngelicIndustries/MobRewindSM/blob/main/wiki/StoneGolem.md).
* Lure a charging [Trawler](https://github.com/AngelicIndustries/MobRewindSM/blob/main/wiki/Trawlers.md) into swallowing lit TNT. Use its shells to coat armor at the Workshop.
* The [Grave Construct](https://github.com/AngelicIndustries/MobRewindSM/blob/main/wiki/GraveConstruct.md) returns immune to arrows if you deal more ranged than melee damage in the first phase.
* Destroy both side heads of [Endorah](https://github.com/AngelicIndustries/MobRewindSM/blob/main/wiki/Endorah.md) to expose the main head for up to 33 seconds.

<a name="pack-setup"></a>
See the [wiki](https://github.com/AngelicIndustries/MobRewindSM/blob/main/wiki/Home.md) for spawn conditions, equipment and [pack setup](https://github.com/AngelicIndustries/MobRewindSM/blob/main/wiki/Spawning.md#survival-requirements).

## Dependencies

Install Mob Rewind: SM and these dependencies on both the client and server.

* [Behavioral](https://github.com/AngelicIndustries/Behavioral) [99a6d1b-snapshot](https://github.com/AngelicIndustries/Behavioral/releases/tag/99a6d1b-snapshot) [![67](images/icons/67.png)](https://67minecraft.com/mod/behavioral) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/Behavioral/releases)
* [Salamander](https://github.com/AngelicIndustries/Salamander) [c897c64-snapshot](https://67minecraft.com/mod/salamander/version/EoVCEj7X) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/salamander) [![67](images/icons/67.png)](https://67minecraft.com/mod/salamander) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/Salamander/releases)
* [Dep Ensurer](https://github.com/AngelicIndustries/DepEnsurer) 0.0.1 or newer [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/dep-ensurer) [![67](images/icons/67.png)](https://67minecraft.com/mod/dep-ensurer) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/DepEnsurer/releases)
* [AngelLib](https://github.com/AngelicIndustries/AngelLib) 1.0.4 or newer [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/angellib) [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/angellib) [![67](images/icons/67.png)](https://67minecraft.com/mod/angellib) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/AngelLib/releases)
* [GTNHLib](https://github.com/GTNewHorizons/GTNHLib) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/gtnhlib) [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/gtnhlib) [![git](images/icons/git.png)](https://github.com/GTNewHorizons/GTNHLib/releases)
* [UniMixins](https://github.com/LegacyModdingMC/UniMixins) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/unimixins) [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/unimixins/versions) [![git](images/icons/git.png)](https://github.com/LegacyModdingMC/UniMixins/releases)

Dep Ensurer downloads [Skarrier Mobs 1.1.2 for Forge 1.20.1](https://www.curseforge.com/minecraft/mc-mods/skarrier-mobs/files/9296241) for client assets.
With the CurseForge build of Dep Ensurer, put `skarrier_mobs-1.1.2-forge-1.20.1.jar` in `depensurer/jars/` manually.
Dedicated servers need the same jar in that folder to generate Stone Circles and Tunnel Gore lairs.

[MCLib Asset Director](https://github.com/makamys/MCLib/wiki/AssetDirector) downloads sounds and sculk particles on first launch.

[Angelica](https://github.com/GTNewHorizons/Angelica/releases) is optional. If installed, use 2.1.6 or newer even with dynamic lights disabled.

## Building

Run `./gradlew build` with JDK 25.

## Credits

* [Skarrier Mobs](https://www.curseforge.com/minecraft/mc-mods/skarrier-mobs) by Skarrier
* [GT:NH buildscript](https://github.com/GTNewHorizons/ExampleMod1.7.10)

## License

[LGPL-3.0-only](https://github.com/AngelicIndustries/MobRewindSM/blob/main/LICENSE). Skarrier Mobs assets are All Rights Reserved and distributed separately.

<br>

![license](images/license_small.png)
