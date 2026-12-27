# Slithers

Slithers and Slither Matriarchs spawn on land in Swampland, Swampland M, Murky Marshlands and Mangrove Swamp at Y 60 or higher. Both use the hostile mob cap and can breathe underwater. A natural Slither spawn forms a group of three to eight. A spawn egg creates one mob.

| Mob | Health | Base damage | Drop |
| --- | ---: | ---: | --- |
| Slither | 5 | 2 | 1 Raw Slither |
| Slither Matriarch | 40 | 5 | 1 or 2 Leeching Glands |

Both gain Regeneration III for three seconds on a successful bite. A Matriarch also grants Strength I to herself and nearby Slithers. Every seven seconds outside a summon, she has a 45% chance to start summoning if her target is within eight blocks. Two or three Slithers appear halfway through the three-second summon.

## Food

* Raw Slither restores two hunger points and causes Hunger for ten seconds.
* Smelt it in a furnace to get Cooked Slither, which restores four hunger points. Eating one awards **Fast Food** and 20 XP the first time.
* A Leeching Gland restores six hunger points and can be eaten at full hunger. It gives Leeching Touch, Slowness II and Weakness for three minutes. Leeching Touch restores half a heart per successful hit.

## Configuration

In `config/mobrewindsm/mobrewindsm.cfg`, set `general.slithers` to `false` to disable both mobs. Use `slitherFood` and `leechingGland` to control their drops separately. The items stay registered so inventories can still load. The Leeching Touch potion ID defaults to 117. If another mod uses it, set `general.leechingTouchPotionId` to a free ID on both sides. IDs above 127 require the EndlessIDs potion module. Restart after changing either setting.
