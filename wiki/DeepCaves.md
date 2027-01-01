# Wroughts and Wretches

## Wrought

Wroughts spawn underground in the Overworld, with block light below 5 and no sky access. They avoid the Deep Dark, Alex's Caves biomes and other Wroughts within 50 blocks on each axis.

The original spawn band is below modern Y 0. The upper limit is Y 128 in 512-block Biomic worlds and Y 32 in 256-block Biomic worlds. In other worlds, `wroughtCeiling` defaults to 16. The upper limit is exclusive.

A Wrought locks its aim before striking. Sidestep during the windup. It can also raise its shield and bash nearby targets. The shield stops damage while raised. Several consecutive shield stances force a cooldown.

Wroughts have 120 health and 6 armor. They drop 3 to 9 Wrought Scales. After a Wither kill, 15% of new Wroughts are alphas with 180 health, higher movement speed, a longer detection range and 8 to 16 additional scales.

## Wretch

Wretches spawn in Forlorn Hollows after the world has recorded a Wither kill. They need cover from the sky and no other Wretch within 60 blocks on each axis. The mod reads Biomic's vertical biome key at the spawn position. Enable `vanillaHabitats` to also allow [deep caves under Roofed Forests](Spawning.md).

A Wretch has 300 health. Eating near one alerts it for 20 seconds. A projectile hit alerts it for 10 seconds. Its detection range increases from 12 to 80 blocks while alert. Its roar weakens nearby targets and knocks back those within 8 blocks.

Swipes apply Armor Crumbling. A bite applies Hemorrhage and heals the Wretch over time. Block the first bite to break off a Wretched Fang and interrupt the attack. Each Wretch has three breakable fangs. It drops one more on death.

Armor Crumbling reduces armor by 3 points per level. Hemorrhage deals damage equal to half the healing amount per level when the target heals. The default potion IDs are 121 and 122. Match these settings on both sides.

## Workshop

Put the material in the first slot and the equipment in the second.

* A Wrought Scale coats a blocking item for 100 blocks. Each block has a 60% chance to reduce Forlorn Barrier wear to one point. On ordinary 1.7.10 blocking swords, this restores durability instead.
* A Wretched Fang coats a sword or tool for 500 hits. At block light 4 or lower, each hit has a 25% chance to double damage and grant four seconds of Regeneration.

## Wretched gear

The Wretched Claymore has 2,631 durability. Sneak to guard. A guarded hit deals 40% damage, starts a four-second guard cooldown and charges the next swing. Swing to launch six fangs that inflict Hemorrhage and grant Regeneration on hit.

Craft the claymore with five fangs (F), one bone (B) and Pure Darkness (D). In worlds without that item, use a Wither Skeleton Skull.

```
 FF
FDF
BF
```

Hold use with the Forlorn Barrier to block. A block fires six piercing fangs that apply Armor Crumbling III and starts a six-second cooldown. The barrier has 1,008 durability. Repair it with a Wretched Fang.

Craft the barrier with four bones, four fangs and a Battlegear 2 iron shield (S). Without the shield, use an iron block.

```
BFB
FSF
BFB
```

## Configuration

Use `wroughts`, `wretches` and `wretchedGear` in `config/mobrewindsm/mobrewindsm.cfg`. Restart after changing the settings. Disabling Wretches also removes the gear recipes.
