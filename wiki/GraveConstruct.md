# Breachers and the Grave Construct

Breachers spawn in the Overworld where block light is zero. Their attack knocks players back and can break blocks up to hardness 2, including stone. Setting `mobGriefing` to false stops the block damage.

After a Wither kill in the dimension, 15% of new Breachers are alphas. A Breacher can carry a skeleton rider. In cold biomes the rider can be an Et Futurum Requiem Stray.

Each Breacher has a 1 in 9 chance to drop a Breacher Skull. Collect three.

## Summoning

Build the following four layers from bottom to top. Each diagram shows a layer from above. B is a Bone Block and S is a Breacher Skull. Leave the dots empty.

```
Base     Stem     Arms     Head
..B..    .....    .....    .....
.BBB.    ..B..    SBBBS    ..S..
..B..    .....    .....    .....
```

You need nine Bone Blocks and three skulls. The arms can run east-west or north-south. Use Et Futurum Requiem's Bone Block if available. Otherwise craft one from nine bone meal. The ritual consumes the structure when the boss spawns. It does nothing on Peaceful.

## Fight

The Grave Construct starts with 150 health. It punches at close range and fires homing skulls at a distance. At half health it summons two totems that give it Resistance III. Destroy the totems to remove the buff.

The damage you dealt in the first phase determines what comes next.

| First phase | Second phase | Attacks | Four totems grant |
| --- | --- | --- | --- |
| More ranged damage | Melee, 200 health, immune to arrows | Punches, spikes and a ground slam | Resistance VI and Speed I |
| More melee damage or a tie | Ranged, 100 health, takes 90% less non-ranged damage | Large skulls, bursts and scatter shots | Speed II |

The second form summons its totems at half health. Defeating it drops six to twelve Semi Living Flesh for [Semi-Living armor](SemiLivingArmor.md) and [Invulnerite templates](Invulnerite.md#upgrade-template).

## Configuration

Edit the general section of `config/mobrewindsm/mobrewindsm.cfg` and restart.

* `breachers=false` disables Breachers and their egg.
* `graveConstructs=false` disables the ritual, boss and phase eggs.

Either setting enables the alternate [Invulnerite recipe](Invulnerite.md#upgrade-template) if the metal is enabled.
