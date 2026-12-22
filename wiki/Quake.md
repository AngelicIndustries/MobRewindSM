# Quake

Quakes are rare desert animals with 80 health. They spawn in the open, alone or in pairs. They resist cactus damage and knockback. When attacked, they can call nearby Quakes for help.

A wild Quake checks for a target within four blocks every three seconds. It has a 70% chance of starting a stomp. The roar comes on tick 47 and the hit on tick 54. The shockwave deals 14 damage and slows victims for two seconds within six blocks on each axis. Other Quakes and the owner are safe.

## Riding

Feed a Quake cactus to tame it. Each cactus has a one-in-three chance of success. The owner can feed it more cactus to heal four health at a time.

Right-click without cactus to ride. Use forward, back, left and right to steer. Attack empty air to stomp. The server enforces a ten-second cooldown between mounted stomps. Sneak to dismount.

With An Extra Touch's decoupled camera active in Shoulder Surfing, movement follows the camera. You can look around while stopped without turning the Quake. Set `mountCamera` to false to disable SM's extra steering support. The `cameraShakes` switch is separate.

## Quake Bones

Quakes drop zero to two bones. Each of these recipes uses four.

* **Quake Boots** use a bone in each outer slot of the top two rows, iron boots in the center and gunpowder in the bottom corners. Repair them with Quake Bones. They grant 20% knockback resistance and reduce fall damage by 60%. A fall of five blocks or more also hits nearby creatures, sparing your pets. A ten-block fall deals eight damage. A fall of at least 100 blocks deals 50.
* **Tremor Bombs** use bones in the corners, TNT in the center, an Observer below the TNT and gunpowder in the remaining slots. The recipe makes four. When no block named `observer` is registered, use a redstone comparator instead.

Prime a Tremor Bomb with flint and steel or a redstone signal. It needs at least two seconds and solid ground before its 24-tick fuse starts. It deals six damage at ground level and up to 51 after a fall of 50 blocks. The shockwave leaves blocks intact.

An Extra Touch can shake the camera on growls and impacts. Its sound rules take priority. Set `quakes` to false to disable this family, or use `quakeBoots` and `tremorBombs` separately.
