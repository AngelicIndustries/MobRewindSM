# Slithers

Slithers and Slither Matriarchs spawn on land in Swampland and Swampland M at Y 60 or higher. Both use the hostile mob cap and can breathe underwater. A natural Slither spawn forms a group of three to eight. A spawn egg creates one mob.

| Mob | Health | Base damage | Drop |
| --- | ---: | ---: | --- |
| Slither | 5 | 2 | 1 Raw Slither |
| Slither Matriarch | 40 | 5 | 1 or 2 Leeching Glands |

Both gain Regeneration III for three seconds on a successful bite. A Matriarch also grants Strength I to herself and nearby Slithers. Every seven seconds outside a summon, she has a 45% chance to start summoning if her target is within eight blocks. Two or three Slithers appear halfway through the three-second summon.

## Food

* Raw Slither restores two hunger points and causes Hunger for ten seconds.
* Smelt it in a furnace to get Cooked Slither, which restores four hunger points.
* A Leeching Gland restores six hunger points and can be eaten at full hunger. It gives Leeching Touch, Slowness II and Weakness for three minutes. Leeching Touch restores half a heart per successful hit.

## Configuration

In `config/mobrewindsm/mobrewindsm.cfg`, set `general.slithers` to `false` to disable both mobs. The items stay registered so inventories can still load. The Leeching Touch potion ID defaults to 117. If another mod uses it, set `general.leechingTouchPotionId` to a free ID from 1 to 127 on both sides. Restart after changing either setting.
