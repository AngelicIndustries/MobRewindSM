# Tunnel Gore

Tunnel Gores guard chambers at the ends of straight underground tunnels. Look for Wrong Deepslate. A Tunnel Gore can hang from a wall or ceiling where the floor gives way. In open air it falls. In Peaceful the guardian stays dormant and the chamber stays locked.

With Angelica dynamic lights, the eyes light up the tunnel during warnings and charges. Supernova in RGB mode gives the light a warm ivory tint. The eyes still glow without either mod.

## Chamber protection

The tunnel approach is mineable. In the treasure chamber, hit a tangled block to see a brief black ripple while the Tunnel Gore guards it. With Twilight Forest installed the ripple uses its moving protection pattern. Otherwise the blocks briefly darken.

Killing the guardian unlocks the chamber. If something prevents it from spawning, the chamber opens immediately. If the guardian disappears or moves beyond its protection range, hit any tangled block. The chamber unlocks permanently if the guardian is still missing or out of range five seconds later. An unloaded guardian counts as missing.

## Original encounter (default)

Mining iron, redstone, lapis, gold, emeralds or diamonds in the tunnel brings the next warning closer. Other blocks have a 15% chance of doing the same.

The first two calls light up the eyes. The third starts the charge and briefly blinds nearby players. The bite deals 350 damage even when the creature is stationary. Stay out of its mouth.

Ordinary attacks cannot kill a Tunnel Gore. Place a Netherite block in the charge path and let the creature run into it. Each time it recoils and finishes retracting, it takes one hit. The third hit kills it and frees the tangled blocks in its chamber. The counter accepts blocks registered as `blockNetherite` in the Ore Dictionary, including Et Futurum Requiem's Netherite block.

## Boss mode

Fight the guardian with ordinary weapons. Netherite blocks no longer trigger recoil or kill it. Killing it opens its original chamber even if it chased you elsewhere.

The guardian calls as soon as it detects a player within 24 blocks or farther along the tunnel. After the warning sequence, it charges. It can cut new passages through walls, climb shafts and dig down through floors. The bite is active during the charge. There is a short recovery after contact before it lunges again.

If it cannot close the distance for four seconds, or takes repeated ranged hits while stuck, it looks for cover. It can use an existing tunnel or dig an escape route. It tries to put 32 blocks between itself and the nearest player and stops early at the end of a short tunnel. It turns around and waits there for 5 to 10 seconds before starting a new warning sequence if it has a target. It stays visible, keeps its remaining health and can still be hit. The chamber stays locked during a chase within protection range.

In both modes, with `mobGriefing` disabled the creature still charges but cannot dig through obstacles. It leaves tile entities and unbreakable blocks intact.

## World generation

Lairs generate in new Overworld chunks with structures enabled. The chamber and tunnel pieces are read at runtime from Skarrier Mobs 1.1.2. For lairs on a dedicated server, place the original Skarrier Mobs 1.1.2 Forge jar in the server's `depensurer/jars/` directory before generating chunks. Without that jar the server still supports eggs and existing mobs.

## Configuration

Use `config/mobrewindsm/mobrewindsm.cfg` and restart after editing. Depth changes affect new chunks. Reward changes apply to any guardian still alive, including those in existing chambers.

* `general.tunnelGores` enables the creature, spawn egg and lairs. Turning it off unlocks each existing chamber when its guardian loads and removes the guardian without mob drops. To keep existing guardians and prevent new chambers, turn off only `tunnelGoreLairs`.
* `general.tunnelGoreProtectionRange` is the maximum distance from the guardian's starting point in blocks. The default is 160, enough for a normal charge. Set it to 0 to disable the lock. This opens new chambers immediately and existing chambers on the first mining attempt.
* `general.tunnelGoreBoss` enables the damageable encounter. The default is false.
* `general.tunnelGoreBossHealth` sets boss HP. The default is 1000.
* `general.tunnelGoreBiteDamage` sets boss bite damage before armor. The default is 30.
* `general.tunnelGoreWarnings` sets the number of calls on detection, from 0 to 10. The default is 2. Zero skips the warning and charges on sight.
* `general.tunnelGoreChargeDelay` adds ticks after the last warning clip. The default is 40. Zero starts the charge as the clip ends.
* `general.tunnelGoreMinDepthOffset` and `general.tunnelGoreMaxDepthOffset` set the floor of the chamber in blocks above the terrain minimum. The default of -1 maps the source height range to each terrain generator. The minimum is Y 0 on ordinary worlds and Y 64 in Biomic's tall Origen worlds. Hohenangst storage alone does not shift the terrain.
* `general.tunnelGoreOres` selects the blocks released when the creature dies. Each line takes the form `slot=modid:block@metadata`. Metadata defaults to zero. Missing or invalid entries leave the original ore in place.

All protected blocks use `mobrewindsm:wrong_deepslate_tangled` with no inventory item. Metadata 0 marks the 287 stone blocks. The other values identify reward slots. Keep using the slot names in `tunnelGoreOres`.

| Slot | Protected block metadata | Positions in a complete chamber |
| --- | ---: | ---: |
| diamond | 1 | 9 |
| emerald | 2 | 11 |
| gold | 3 | 17 |
| invulnerite | 4 | 3 |

Setting both offsets to 5 puts chamber floors at Y 5 in ordinary worlds and Y 69 in tall Biomic worlds.

Outside tall Biomic worlds, a floor at Y 0 prevents placement. If the offsets always select Y 0, the mod logs a warning at startup. Use a positive offset or reset both settings to `-1`.

For example, `invulnerite=minecraft:diamond_ore` makes the three invulnerite positions release vanilla diamond ore. The slots affect the guarded chamber only. They do not change loose ores in the approach tunnel.

## Wrong Deepslate building blocks

Smelt Cobbled Wrong Deepslate to get Wrong Deepslate. Use a 2x2 square to progress from Wrong Deepslate to polished blocks, bricks and tiles. Smelt bricks to crack them. Stack two cobbled slabs to make a chiseled block.

Cobbled, polished, brick and tile variants have stairs, slabs and walls. The cobbled slab recipe takes smelted Wrong Deepslate as in Skarrier Mobs 1.1.2. The other cobbled shapes use cobbled blocks. Et Futurum Requiem 2.7.10 provides a decorative stonecutter without a recipe interface, so use the crafting grid for these shapes. Set deepslateShapes to false to hide these decorations and remove their recipes.
