# Configuration

Edit the `general` section of `config/mobrewindsm/mobrewindsm.cfg` or use the Mods menu. Match client and server settings and restart after changing them.

**For an existing world, prefer the individual switches.** They keep registry names available for loading saves. Turning off a mob disables its spawns and eggs and can remove existing individuals when loaded. Shared effects may still occupy potion IDs.

**For a new pack, `B:enabled=false` skips all SM gameplay registration.** This includes items, blocks, entities, effects, enchantments, recipes and achievements. Forge still loads the mod and its required dependencies. Switching this off in an existing world can cause missing mappings and data loss. Back up the world first.

## Common settings

| Switch | What turning it off does |
| --- | --- |
| `naturalSpawns` | Stops SM adding biome entries. External rosters such as Just Another Spawner have their own settings. |
| `vanillaHabitats` | Keeps Dangles, Blares, Wretches and Crimlins in their [original habitats](Spawning.md). Off by default. |
| `spawnEggs` | Hides creative spawn eggs and disables their use by players and dispensers. Survival Snap Eggs are separate. |
| `tunnelGoreLairs`, `stoneCircles` | Stops the corresponding structure from generating in new chunks. |
| `achievements` | Disables the SM page and XP rewards. |
| `workshop` | Disables the recipe, interface, repairs and coating bonuses. Break existing Workshops to retrieve their contents. |
| `mountCamera` | Disables SM's steering adjustments for An Extra Touch's decoupled camera while riding a Quake. |
| `cameraShakes` | Stops SM shakes through An Extra Touch. |
| `dynamicLights` | Stops SM mobs and projectiles from lighting their surroundings. Glowing textures remain visible. |
| `glowinOutlines` | Stops the Glowin outline. Night Vision still works. |

## Dynamic lighting

Turn on dynamic lights in Angelica. Supernova in RGB mode adds color. Both mods are optional. Angelica's entity filters can disable individual light sources.

* Glowins and Serenes cast yellow light. Serenes brighten during their action animation.
* Dragger and Viruleon eyes glow red. Wretches, Freezes, alpha Breachers and alpha Wroughts also light their surroundings.
* The Grave Construct, its two second-phase forms, totems, skulls and bullets cast green light. Shields and charging attacks brighten the area. Spikes stay dark.
* Tunnel Gore eyes glow continuously. Hellamanders light up when ignited. Istukan's light changes with the blessing or curse.
* Roe, Voidrakes, Endorah and their glowing attacks cast pink or violet light. Fire breath, freezing shots, acid, Flore spit and Healing Flesh have their own colors.

## Mob families

| Group | Switches |
| --- | --- |
| Swamps and forests | `slithers`, `gadlisks`, `glowins`, `serenes`, `dangles`, `dangleMutations`, `carniflores`, `zombiflores` |
| Deserts and badlands | `snaps`, `snapTraps`, `trawlers`, `quakes`, `viruleons` |
| Underground | `tunnelGores`, `draggers`, `breachers`, `eaters`, `gorgers`, `wroughts`, `wretches`, `bowlders`, `blares` |
| Ice and oceans | `frosts`, `freezes`, `krill` |
| Structures and rituals | `graveConstructs`, `stoneGolems`, `istukans`, `endorah` |
| Raiders | `ragers`, `sorcerers`, `carnagers` |
| Nether and End | `crimlins`, `hellamanders`, `roes`, `voidrakes` |

Use `tunnelGores` to disable the mob. The separate `tunnelGoreBoss` setting selects the encounter rules. See [Tunnel Gore](TunnelGore.md) for health, warning, depth and ore settings.

## Equipment and materials

| Group | Switches |
| --- | --- |
| Drops and crafting | `slitherFood`, `leechingGland`, `trawlerShells`, `draggerSilk`, `crushingPauldron` |
| Stone and metal | `wrongDeepslate`, `deepslateShapes`, `invulnerite`, `invulneriteArmor`, `resisteel`, `deepAlloy` |
| Equipment | `semiLivingArmor`, `wretchedGear`, `quakeBoots`, `tremorBombs`, `shrapnelArrows`, `morgenstern`, `serraxe`, `behemothBlade`, `infernalCrown` |

Some content depends on other switches. For example, the Crushing Pauldron recipe requires both shell and silk, and a Tunnel Gore lair needs Wrong Deepslate. To keep lairs and hide only the decorative blocks, turn off `deepslateShapes`.

The [deferred items and effects](Relics.md) are absent even when all features are enabled.
