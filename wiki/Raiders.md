# Raiders

Use the spawn eggs or summon `mobrewindsm.rager`, `mobrewindsm.sorcerer` or `mobrewindsm.carnager`. Minecraft 1.7.10 has no village raids. These three have no natural spawns yet. Manual Carnager spawns are available before the Wither is defeated.

## Rager

Ragers prefer villagers, also attack players and flee Iron Golems. Hitting a villager turns their eyes red and starts six seconds of rage. They refresh Strength I and Speed I while enraged.

## Sorcerer

A Sorcerer knocks enemies away. After spending 13 seconds near other raiders it prepares a spell for four seconds. The spell affects the caster, other raiders and witches within ten blocks on each axis. It grants Regeneration VI for two seconds, Speed II for seven seconds or Strength II for seven seconds.

## Carnager

Carnagers have 300 health. They can strike for 40 damage straight ahead or chase a target and sweep every half second for seven seconds. Both attacks can damage terrain when `mobGriefing` is enabled.

Each Carnager egg rolls independently for a rider, a spawner and a totem, each with a 50% chance. The rider is a Sorcerer in this port. The spawner has a 50% chance every 15 seconds to release three or four Ragers, up to eleven groups. A totem activates once when a hit lands while the Carnager is already below 30 health. It sets health to 60 and grants Regeneration IX and Resistance II before damage applies.

Set `ragers`, `sorcerers` or `carnagers` to false to disable that mob and its egg. Disabling Ragers stops reinforcements. Disabling Sorcerers prevents riders.
