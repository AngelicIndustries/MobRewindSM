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

![Endorah spreads its wings at sunset](https://67minecraft-public.s3.eu-central-003.backblazeb2.com/data/YpNtsKOn/images/99dc985e3b740590a37b37a2741c3ec2e32e4c95.png)

## First encounters

* **Swamps** - Watch the Slither Matriarch while you fight the smaller Slithers. She can call another brood.
* **Deserts** - Feed a Quake cactus to tame it. Mount it with an empty hand and attack the air to stomp.
* **Roofed forests** - Tame a Glowin with glowstone dust. It grants Night Vision to nearby creatures. Right-click with an empty hand to switch between staying and following.
* **Stone Circles** - Mine the unfinished statue three times to wake a Stone Golem. Keep it close and try a stone pickaxe.
* **Bamboo jungles** - Dangles hide among the stalks until you come within four blocks.

![A Slither Matriarch with her brood by the water](https://67minecraft-public.s3.eu-central-003.backblazeb2.com/data/YpNtsKOn/images/b4ce1993956c49f74b033bb77471e06a81937988.png)

## Hunts and rewards

* **Trawler** - Kill a Wither to unlock Trawlers in that dimension's mesas. When one opens its jaws, put lit TNT in its path. If it swallows the TNT, the blast kills it and leaves the terrain intact. Take its shells to the Workshop to coat armor.
* **Grave Construct** - Summon it with three Breacher Skulls and nine Bone Blocks. Favor arrows in the first phase and it returns immune to arrows. Favor melee and it returns with ranged attacks and resistance to close hits. Break its totems and collect Semi-Living Flesh to craft armor.
* **Endorah** - Build the ritual with three Dragon Heads, three Blocks of Void Scale and a beacon on Easy or harder. Attack the side heads first. Each can grow back after 33 seconds.

![The Grave Construct in front of a stone arch](https://67minecraft-public.s3.eu-central-003.backblazeb2.com/data/YpNtsKOn/images/d9ecc98dd76864ef2a1b214694df6adc3c9cbde3.png)

See the [creature and equipment guide](wiki/Home.md) for the full list.

## Dependencies

Install Mob Rewind: SM and these dependencies on both the client and server.

* [Behavioral](https://github.com/AngelicIndustries/Behavioral) [99a6d1b-snapshot](https://github.com/AngelicIndustries/Behavioral/releases/tag/99a6d1b-snapshot) [![67](images/icons/67.png)](https://67minecraft.com/mod/behavioral) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/Behavioral/releases)
* [Salamander](https://github.com/AngelicIndustries/Salamander) [c897c64-snapshot](https://67minecraft.com/mod/salamander/version/EoVCEj7X) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/salamander) [![67](images/icons/67.png)](https://67minecraft.com/mod/salamander) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/Salamander/releases)
* [Dep Ensurer](https://github.com/AngelicIndustries/DepEnsurer) 0.0.1 or newer [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/dep-ensurer) [![67](images/icons/67.png)](https://67minecraft.com/mod/dep-ensurer) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/DepEnsurer/releases)
* [AngelLib](https://github.com/AngelicIndustries/AngelLib) 1.0.4 or newer [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/angellib) [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/angellib) [![67](images/icons/67.png)](https://67minecraft.com/mod/angellib) [![git](images/icons/git.png)](https://github.com/AngelicIndustries/AngelLib/releases)
* [GTNHLib](https://github.com/GTNewHorizons/GTNHLib) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/gtnhlib) [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/gtnhlib) [![git](images/icons/git.png)](https://github.com/GTNewHorizons/GTNHLib/releases)
* [UniMixins](https://github.com/LegacyModdingMC/UniMixins) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/unimixins) [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/unimixins/versions) [![git](images/icons/git.png)](https://github.com/LegacyModdingMC/UniMixins/releases)

Clients need [Skarrier Mobs 1.1.2 for Forge 1.20.1](https://www.curseforge.com/minecraft/mc-mods/skarrier-mobs/files/9296241) for assets. Dep Ensurer downloads it automatically. For manual installation or the CurseForge build of Dep Ensurer, put `skarrier_mobs-1.1.2-forge-1.20.1.jar` in `depensurer/jars/` before launching.

Dedicated servers can start without the original jar. To generate Stone Circles and Tunnel Gore lairs, put the same jar in the server's `depensurer/jars/` folder before exploring new chunks and enable Generate Structures.

[Angelica](https://github.com/GTNewHorizons/Angelica/releases) is optional. If installed, it must be version 2.1.6 or later, even with dynamic lights disabled.

Allow internet access on first launch for [MCLib Asset Director](https://github.com/makamys/MCLib/wiki/AssetDirector). The client uses it for newer Minecraft sounds and sculk particles.

## Pack setup

Edit `config/mobrewindsm/mobrewindsm.cfg` on both sides to adjust spawns, creature families and structures. Restart after changing the settings.

* The default Tunnel Gore encounter needs a Netherite block registered as `blockNetherite` in the Ore Dictionary. If the pack has none, set `tunnelGoreBoss=true` to fight the guardian with weapons.
* The Heart of Tranquility needs a Heart of the Sea or a configured Serene ingredient. Deep Alloy needs sources of Warden Veins, Echo Shards and Sculk Catalysts. Use `echoShards` for input substitutes and [`echoShardOutput`](wiki/DeepAlloy.md#echo-shard-recipe) to choose the crafted item or disable the recipe.
* Outer End encounters need suitable terrain. Raiders are available through eggs and commands. Relics, craftable totems and Decayerite are disabled.

Back up worlds from earlier development builds before upgrading. Some items from those builds are no longer registered.

See [configuration](wiki/Configuration.md), [natural spawning](wiki/Spawning.md) and [deferred content](wiki/Relics.md).

## Building

Run `./gradlew build` with JDK 25. Run the Skarrier Mobs game tests with `./gradlew runServer -PgameTests=sm.`.

## Credits

* [Skarrier](https://www.curseforge.com/minecraft/mc-mods/skarrier-mobs) for the original Skarrier Mobs
* [GT:NH buildscript](https://github.com/GTNewHorizons/ExampleMod1.7.10)
* Screenshots taken with Angelica, Complementary Reimagined r5.10.1 and Euphoria Patches 1.11.7. Shaders are optional.

## License

[LGPLv3](LICENSE). Skarrier Mobs is All Rights Reserved and distributed separately.

<br>

![license](images/license_small.png)
