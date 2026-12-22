# Carniflores and Zombiflores

Both mobs attack players and grow flying Flore Heads. Follow the green stems to identify which heads belong to which host. The heads bite, charge and spit volleys of one to three projectiles. A projectile deals 4 damage and applies Poison for ten seconds. Blocking prevents the poison.

| | Carniflore | Zombiflore |
| --- | --- | --- |
| Health | 60 | 20 |
| Melee damage | 8 | 3 |
| Movement | Rooted | Walks |
| Heads on first attack | 2 | 1 |
| Maximum heads | 6 | 2 |
| While heads are alive | Resistance V | Resistance III |
| Heads killed to stop regrowth | 4 | 2 |

Kill the heads to remove Resistance. The host can grow another head every 7.5 seconds while it has a target. Once enough heads die, angry particles signal a 12-second pause in regrowth. A Carniflore also has Regeneration I. A Zombiflore is undead.

## Spawning

Carniflores spawn alone in jungles at Y 60 or higher, at least 50 blocks apart. Zombiflores can also spawn in jungle edges. They spawn alone or in pairs where block light is 2 or lower. Both can spawn in modded Lush Caves biomes. Carniflores have no minimum height there and use the lush skin.

Use the spawn eggs or `/summon mobrewindsm.carniflore` and `/summon mobrewindsm.zombiflore`. Switch to survival to trigger the first attack.

## Configuration

In the general section of `config/mobrewindsm/mobrewindsm.cfg`, set `carniflores` or `zombiflores` to `false` and restart to disable that mob and its egg. Existing disabled hosts disappear when loaded. Heads disappear once their own host is gone.
