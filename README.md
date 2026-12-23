# Mob Rewind: SM

An unofficial backport of [Skarrier Mobs](https://www.curseforge.com/minecraft/mc-mods/skarrier-mobs) to Minecraft 1.7.10.

![logo](images/logo_small.png)

[![hub](images/badges/github.png)](https://github.com/AngelicIndustries/MobRewindSM/releases)
![forge](images/badges/forge.png)
[![cord](images/badges/cord.png)](https://discord.gg/xAWCqGrguG)

<!-- Not published yet
[![curse](images/badges/curse.png)](https://www.curseforge.com/minecraft/mc-mods/mob-rewind-sm)
[![modrinth](images/badges/modrinth.png)](https://modrinth.com/mod/mob-rewind-sm)
[![67](images/badges/67.png)](https://67minecraft.com/mod/mob-rewind-sm)
[![maven](images/badges/maven.png)](https://maven.angelic.industries/#/releases/industries/angelic/mobrewindsm/MobRewindSM)
-->

## Features

* [Slithers and Slither Matriarchs](wiki/Slithers.md) in swamps.
* [Snaps](wiki/Snaps.md) in deserts and Snap Eggs that place traps.
* [Trawlers](wiki/Trawlers.md) in mesas after a Wither kill.
* [Tunnel Gores](wiki/TunnelGore.md) and underground Wrong Deepslate chambers.
* [Invulnerite](wiki/Invulnerite.md) tools and armor.
* [Carniflores and Zombiflores](wiki/Flores.md) in jungles.
* [Draggers](wiki/Draggers.md), Dragger Silk and Silk Blocks.
* [Breachers and the Grave Construct](wiki/GraveConstruct.md).
* [Semi-Living armor](wiki/SemiLivingArmor.md) with bite and spike attacks.
* [Wroughts and Wretches](wiki/DeepCaves.md), Workshop coatings, the Wretched Claymore and the Forlorn Barrier.
* [Eaters and Gorgers](wiki/Burrowers.md) and Acidic Bile.
* [Frosts and Freezes](wiki/Freezing.md).
* [Dangles, Glowins, Gadlisks and Viruleons](wiki/ForestsAndSwamps.md).
* [Bowlders, Bowlder Dust and Shrapnel Arrows](wiki/Bowlder.md).
* [Quakes, Quake Boots and Tremor Bombs](wiki/Quake.md).
* [Stone Golems and Stone Affinity](wiki/StoneGolem.md).
* [Ragers, Sorcerers and Carnagers](wiki/Raiders.md).
* [Istukan, blessings and curses](wiki/Istukan.md).
* [Endorah and Dragon Heads](wiki/Endorah.md).
* [Krill](wiki/Krill.md) in oceans.
* [Serenes and the Heart of Tranquility](wiki/Serene.md).
* [Blares and the Blaring Horn](wiki/Blare.md).
* [Crimlins, Hellamanders and their Workshop coatings](wiki/Nether.md).
* [Behemoth Blade, Serraxe and Infernal Crown](wiki/NetherGear.md).
* [Resisteel and the Morgenstern](wiki/Resisteel.md).
* [Deep Alloy and Warden Vein coatings](wiki/DeepAlloy.md).
* [Roe, Voidrakes and their drops](wiki/OuterEnd.md).
* Trawler Shells, the Workshop and the Crushing Pauldron.
* Spawn eggs for all wild mobs.
* Raw Slither, Cooked Slither and the Leeching Gland.

See [configuration](wiki/Configuration.md) for the master switch and individual controls. See [natural spawning](wiki/Spawning.md) for Biomic habitats, height ranges and the optional Adventura Arcana roster additions.

## Dependencies

Install Mob Rewind: SM and these dependencies on both the client and server.

* [Behavioral](https://github.com/AngelicIndustries/Behavioral) [2ea3377-snapshot](https://github.com/AngelicIndustries/Behavioral/releases/tag/2ea3377-snapshot) [![67](images/icons/67.png)](https://67minecraft.com/mod/behavioral) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/Behavioral/releases)
* [Salamander](https://github.com/AngelicIndustries/Salamander) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/salamander) [![67](images/icons/67.png)](https://67minecraft.com/mod/salamander) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/Salamander/releases)
* [Dep Ensurer](https://github.com/AngelicIndustries/DepEnsurer) 0.0.1 or newer [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/dep-ensurer) [![67](images/icons/67.png)](https://67minecraft.com/mod/dep-ensurer) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/DepEnsurer/releases)
* [AngelLib](https://github.com/AngelicIndustries/AngelLib) 1.0.4 or newer [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/angellib) [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/angellib) [![67](images/icons/67.png)](https://67minecraft.com/mod/angellib) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/AngelLib/releases)
* [GTNHLib](https://github.com/GTNewHorizons/GTNHLib) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/gtnhlib) [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/gtnhlib) [![git](images/icons/git.png)](https://github.com/GTNewHorizons/GTNHLib/releases)
* [UniMixins](https://github.com/LegacyModdingMC/UniMixins) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/unimixins) [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/unimixins/versions) [![git](images/icons/git.png)](https://github.com/LegacyModdingMC/UniMixins/releases)

On the client, Dep Ensurer reads assets from [Skarrier Mobs 1.1.2 for Forge 1.20.1](https://www.curseforge.com/minecraft/mc-mods/skarrier-mobs/files/9296241) at runtime.
Dedicated servers can run without the original jar. To generate Tunnel Gore lairs and Stone Circles, place it in the server's `depensurer/jars/` folder.

The client loads Minecraft 1.20.1 sounds and the Minecraft 1.20.4 client jar for sculk particles using the bundled [MCLib Asset Director](https://github.com/makamys/MCLib/wiki/AssetDirector). If an event is missing, SM uses a 1.7.10 sound.

## Building

Run `./gradlew build` with JDK 25. Run the Slither game tests with `./gradlew runServer -PgameTests=sm.`.

## Credits

* [Skarrier](https://www.curseforge.com/minecraft/mc-mods/skarrier-mobs) for the original Skarrier Mobs
* [GT:NH buildscript](https://github.com/GTNewHorizons/ExampleMod1.7.10)

## License

[LGPLv3](LICENSE). Skarrier Mobs is All Rights Reserved and distributed separately.

<br>

![license](images/license_small.png)
