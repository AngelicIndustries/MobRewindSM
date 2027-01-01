# Natural spawning

Mob Rewind registers ordinary biome spawn entries. The mob's own checks still apply, including light, height, spacing, difficulty and progression. Eggs and summoning commands bypass many of these checks. Use the switches in `config/mobrewindsm/mobrewindsm.cfg` to disable individual families.

With a matching Behavioral build, the built-in spawner checks height, sky access and Wither progression for relevant species before drawing a mob. For example, an Eater contributes no weight at Y 70 in a vanilla world. Individual mobs still check their final placement. Set a species to `mode=external` in `config/mobrewindsm/spawning.cfg` if another spawner should own its rules.

If your world lacks the matching modern biomes, enable `vanillaHabitats` in
`config/mobrewindsm/mobrewindsm.cfg` and restart. This option is off by default.
It adds the following habitats and keeps the existing progression requirements.

| Mob | Additional habitat |
| --- | --- |
| Dangle | Jungle and Jungle Hills at Y 64 or higher in regular worlds |
| Blare | Dark caves at least 10 blocks below the surface in Extreme Hills and Extreme Hills+ |
| Wretch | Covered caves at least 32 blocks below Roofed Forest, light level 7 or lower, after a Wither kill |
| Crimlin | Netherrack in the vanilla Hell biome in the Nether after a Wither kill |

Ordinary Ice Plains and Taiga have neither Frost nor Freeze. Both can spawn under open sky in Ice Plains Spikes and Frosty Fingers. After a Wither kill, Freeze can also spawn in Frozen Peaks and Snowy Slopes. Wretch requires covered ground in Forlorn Hollows after a Wither kill.

## Biomic

The mod uses Biomic's biome at the spawn block for cave checks. For example, a Carniflore in Lush Caves uses the lush skin even when the surface above it is a different biome. A Blare requires Dripstone Caves.

| Habitat | Biomic locations | Mobs |
| --- | --- | --- |
| Swamp | Murky Marshlands, Mangrove Swamp | Slither, Slither Matriarch. Gadlisks use Murky Marshlands only. |
| Desert | Desert Dunes, Golden Desert Spikes | Snap, Quake, Viruleon |
| Badlands | Badlands Balconies, Mesa Monuments, Carving Creaks | Trawler, Viruleon |
| Bamboo jungle | Bamboo Basin | Dangle, Carniflore, Zombiflore |
| Dark forest | Black Forest | Glowin |
| Birch forest | Silver Birch Forest | Serene |
| Ocean | Temperate Ocean, Frozen Ocean, Iceberg Ocean | Krill |
| Ice spikes | Frosty Fingers | Frost, Freeze |
| Crimson forest | Crimson Forest (Tartarus) | Crimlin on crimson nylium |
| Nether wastes | Corrupted Wastes, Flaming Hellscapes, Torrid Crags | Hellamander |

In 512-block Biomic Overworlds, add 128 to modern Y. The extra height alone does not shift terrain in a vanilla world. In 256-block Biomic worlds the underground range is compressed.

| Mob | Modern Y | 512-block Biomic Y |
| --- | --- | --- |
| Wrought | Below 0 | Below 128 |
| Eater | 1 to 39 | 129 to 167 |
| Gorger | -19 to 39 | 109 to 167 |
| Bowlder | Below 40 | Below 168 |

## Adventura Arcana roster draft

The pack's Just Another Spawner fork gives unlisted entities weight zero in each biome group its roster manages. The [draft additions](AdventuraArcana-spawns.json) cover 24 entity types in 154 groups. They keep the mod's weights and group sizes. The height bands assume the pack's 512-block Biomic terrain.

The file contains additions to merge into `config/JustAnotherSpawner/Roster.json`. It is incomplete as a standalone roster.

1. Add the `SM Overworld` habitat to the existing `habitats` object.
2. For each listed biome, keep its current entries. Wrap a single string or object in an array. Append the elements of the draft array to that array.
3. Keep the existing `types` and all other biomes. Restart the game.

The draft leaves the End's normal spawn entries alone. With the default settings, Wretches require Forlorn Hollows. The test pack had no matching group. Stone Circles and Tunnel Gore chambers use world generation, and the summoning rituals have their own triggers. None of them need roster entries.

The isolated pack loaded all 950 combinations of mob and biome with their listed weights and group sizes. A spawn check found Eaters, a Wrought and a Dragger underground and a Frost in Frosty Fingers. This checks registration and a sample of natural spawns. The weights still need playtesting alongside the pack's other mobs.

## Survival requirements

* Enable Generate Structures and put the Skarrier Mobs 1.1.2 jar in the server's `depensurer/jars/` folder before exploring new chunks. [Tunnel Gore lairs](TunnelGore.md) and [Stone Circles](StoneGolem.md) use its templates.
* The default Tunnel Gore encounter needs a Netherite block registered as `blockNetherite` in the Ore Dictionary. If the pack has none, set `tunnelGoreBoss=true` to let players kill the guardian with weapons.
* [Serenes](Serene.md) turn a Heart of the Sea or a substitute from `sereneIngredients` into a Heart of Tranquility for [Istukan](Istukan.md).
* [Deep Alloy](DeepAlloy.md) needs sources of Warden Veins, Echo Shards and Sculk Catalysts. Use `echoShards` for input substitutes and [`echoShardOutput`](DeepAlloy.md#echo-shard-recipe) to choose the crafted item or disable the recipe.
* [Raiders](Raiders.md) use eggs and commands. Vanilla 1.7.10 lacks raids and the terrain for [outer End encounters](OuterEnd.md).

Back up worlds from earlier development builds before upgrading. Check [deferred content](Relics.md) for items that are no longer registered.
